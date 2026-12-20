package com.rabie.tv2.castproxy;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.*;
import java.util.regex.*;
import com.rabie.tv2.core.common.memory.*;
import com.rabie.tv2.features.dlna.live.*;
import com.rabie.tv2.core.common.diagnostics.Diag;
import com.rabie.tv2.core.storage.*;
import com.rabie.tv2.domain.sources.*;

/** Independent, token-gated LAN relay for Google Cast. Not used by DLNA. */
public final class CastRelay143 implements Closeable {
 private final String source;private final boolean live;private final Map<String,String> headers;
 private final String token=UUID.randomUUID().toString().replace("-","");
 private final Map<String,String> routes=Collections.synchronizedMap(new LinkedHashMap<String,String>(128,.75f,true){protected boolean removeEldestEntry(Map.Entry<String,String> e){return size()>2048;}});
 private final Set<Socket> clients=Collections.synchronizedSet(new HashSet<Socket>());
 private final Set<HttpURLConnection> upstreams=Collections.synchronizedSet(new HashSet<HttpURLConnection>());
 private final ThreadPoolExecutor workers=new ThreadPoolExecutor(2,6,30,TimeUnit.SECONDS,new ArrayBlockingQueue<Runnable>(16));
 private ServerSocket server;private final TsWindow143 ts=new TsWindow143();
 private final boolean reconnectLive;private volatile int reconnects;
 private volatile boolean running;private volatile int mode;private volatile String error=""; // 1 HLS, 2 TS, 3 file
 public CastRelay143(String source,boolean live,Map<String,String> headers){this(source,live,headers,true);}
 /** Finite-source mode is for fixture tests only; production live sources always reconnect. */
 public CastRelay143(String source,boolean live,Map<String,String> headers,boolean reconnectLive){this.source=source;this.live=live;this.headers=new HashMap<>(headers);this.reconnectLive=reconnectLive;}
 public int reconnects(){return reconnects;}
 public int bufferedSegments(){return ts.snapshot().size();}
 public int port(){return server==null?0:server.getLocalPort();}
 public String error(){return error;}
 public String mediaPath(){return "/"+token+ (live?"/live.m3u8":"/file");}
 public String contentType(){return live?"application/x-mpegURL":fileMime(source);}
 public boolean start()throws Exception{
  URL u=new URL(source);if(!u.getProtocol().equals("http")&&!u.getProtocol().equals("https"))throw new IOException("Unsupported URL");
  server=new ServerSocket();server.bind(new InetSocketAddress("0.0.0.0",0));running=true;
  Thread accept=new Thread(()->{while(running){try{Socket client=server.accept();clients.add(client);try{workers.execute(()->{try{serve(client);}catch (Exception ignored) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(ignored); }finally{clients.remove(client);try{client.close();}catch (Exception ignored) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(ignored); }}});}catch(RejectedExecutionException e){clients.remove(client);client.close();}}catch(IOException e){break;}}},"CastRelay-accept");accept.setDaemon(true);accept.start();
  if(!live){mode=3;return true;}
  Thread reader=new Thread(()->readLive(),"CastRelay-source");reader.setDaemon(true);reader.start();
  long end=System.currentTimeMillis()+35000;
  while(running&&mode==0&&System.currentTimeMillis()<end)Thread.sleep(50);
  if(mode==2&&!ts.awaitSegments(3,Math.max(1,end-System.currentTimeMillis()))){error="No playable TS segments received";return false;}
  return mode==2?bufferedSegments()>=3:mode>0&&error.isEmpty();
 }
 private void readLive(){
  int failures=0;
  while(running){HttpURLConnection c=null;long received=0;
   try{
    c=open(source,null);if(c.getResponseCode()<200||c.getResponseCode()>=300)throw new IOException("Upstream HTTP "+c.getResponseCode());
    BufferedInputStream in=new BufferedInputStream(c.getInputStream(),32768);in.mark(1024);byte[] peek=new byte[512];int n=in.read(peek);in.reset();
    String beginning=n>0?new String(peek,0,n,StandardCharsets.UTF_8).trim():"";
    if(beginning.startsWith("\uFEFF"))beginning=beginning.substring(1).trim();
    if(beginning.startsWith("#EXTM3U")){if(mode==2)throw new IOException("Source changed format");mode=1;return;}
    boolean sync=false;for(int i=0;i<n;i++)if((peek[i]&255)==0x47){sync=true;break;}
    if(!sync)throw new IOException("Live source is neither HLS nor MPEG-TS");
    mode=2;error="";byte[] buf=new byte[32768];while(running&&(n=in.read(buf))!=-1){received+=n;ts.feed(buf,0,n);}
    if(!running)return;
    if(!reconnectLive){ts.finish();return;}
   }catch(Exception e){if(!running)return;error=e instanceof SocketTimeoutException?"Upstream read timeout":"Live source interrupted";}
   finally{release(c);}
   if(!reconnectLive){ts.close();return;}
   // A useful interval resets the consecutive-failure budget, not a few stray bytes.
   if(received>=1024*1024)failures=0;
   failures++;if(failures>5){error="Live reconnect attempts exhausted";ts.close();return;}
   reconnects++;ts.reconnect();
   try{Thread.sleep(Math.min(4000,500L*failures));}catch(InterruptedException e){return;}
  }
 }
 private HttpURLConnection open(String target,String range)throws Exception{
  URL url=new URL(target);URL original=new URL(source);
  for(int redirect=0;redirect<6;redirect++){
   if(!url.getProtocol().equals("http")&&!url.getProtocol().equals("https"))throw new IOException("Invalid redirect");
   HttpURLConnection c=(HttpURLConnection)url.openConnection();upstreams.add(c);c.setConnectTimeout(10000);c.setReadTimeout(15000);c.setInstanceFollowRedirects(false);c.setRequestProperty("Accept-Encoding","identity");
   boolean same=sameOrigin(url,original);
   for(Map.Entry<String,String> h:headers.entrySet()){
    String key=h.getKey().toLowerCase(Locale.ROOT);
    boolean connectionHeader=key.equals("host")||key.equals("connection")||key.equals("content-length")||key.equals("proxy-connection");
    boolean credentialHeader=key.equals("authorization")||key.equals("cookie")||key.equals("cookie2")||key.equals("proxy-authorization")||key.equals("referer")||key.equals("x-user-agent");
    if(!connectionHeader&&(same||!credentialHeader))c.setRequestProperty(h.getKey(),h.getValue());
   }
   if(range!=null)c.setRequestProperty("Range",range);
   int code;try{code=c.getResponseCode();}catch(Exception e){release(c);throw e;}
   if(code==301||code==302||code==303||code==307||code==308){String loc=c.getHeaderField("Location");release(c);if(loc==null)throw new IOException("Missing redirect");URL next=new URL(url,loc);if(url.getProtocol().equalsIgnoreCase("https")&&next.getProtocol().equalsIgnoreCase("http"))throw new IOException("TLS downgrade blocked");url=next;continue;}
   return c;
  }throw new IOException("Too many redirects");
 }
 private static boolean sameOrigin(URL a,URL b){
  int aPort=a.getPort()<0?a.getDefaultPort():a.getPort();int bPort=b.getPort()<0?b.getDefaultPort():b.getPort();
  return a.getProtocol().equalsIgnoreCase(b.getProtocol())&&a.getHost().equalsIgnoreCase(b.getHost())&&aPort==bPort;
 }
 private void release(HttpURLConnection c){if(c!=null){upstreams.remove(c);c.disconnect();}}
 private void serve(Socket socket)throws Exception{
  socket.setSoTimeout(10000);InputStream input=socket.getInputStream();ByteArrayOutputStream header=new ByteArrayOutputStream(1024);int state=0;
  while(header.size()<16384){int value=input.read();if(value<0)return;header.write(value);state=(state==0&&value==13)?1:(state==1&&value==10)?2:(state==2&&value==13)?3:(state==3&&value==10)?4:0;if(state==4)break;}
  if(state!=4)return;
  String[] lines=new String(header.toByteArray(),StandardCharsets.US_ASCII).split("\r\n");String[] first=lines[0].split(" ");if(first.length<2||first[1].length()>8192)return;String method=first[0],path=first[1];String range=null;
  for(int i=1;i<lines.length;i++)if(lines[i].toLowerCase(Locale.US).startsWith("range:"))range=lines[i].substring(6).trim();
  OutputStream out=socket.getOutputStream();String prefix="/"+token+"/";
  if(!path.startsWith(prefix)){respond(out,404,"text/plain",new byte[0],false);return;}
  if(method.equals("OPTIONS")){respond(out,204,"text/plain",new byte[0],true);return;}
  if(!method.equals("GET")&&!method.equals("HEAD")){respond(out,405,"text/plain",new byte[0],true);return;}
  boolean head=method.equals("HEAD");String route=path.substring(prefix.length());
  if(route.equals("live.m3u8")&&mode==2){if(!ts.await(12000)){respond(out,503,"text/plain",new byte[0],head);return;}respond(out,200,"application/x-mpegURL",ts.playlist().getBytes(StandardCharsets.UTF_8),head);return;}
  if(route.startsWith("segment/")&&mode==2){try{long id=Long.parseLong(route.substring(8).replace(".ts",""));byte[] data=ts.segment(id);respond(out,data==null?404:200,"video/mp2t",data==null?new byte[0]:data,head);}catch(Exception e){respond(out,404,"text/plain",new byte[0],head);}return;}
  String target=route.equals("live.m3u8")||route.equals("file")?source:routes.get(route);
  if(target==null){respond(out,404,"text/plain",new byte[0],head);return;}
  HttpURLConnection c=null;
  try{c=open(target,range);int code=c.getResponseCode();if(code<200||code>=300){respond(out,code,"text/plain",new byte[0],head);return;}
   String type=c.getContentType();if(type==null)type=fileMime(target);
   BufferedInputStream body=new BufferedInputStream(c.getInputStream(),32768);body.mark(512);byte[] sample=new byte[256];int n=body.read(sample);body.reset();String start=n>0?new String(sample,0,n,StandardCharsets.UTF_8).replace("\uFEFF","").trim():"";
   if(start.startsWith("#EXTM3U")){
    byte[] bytes=readLimited(body,2*1024*1024);String manifest=rewrite(new String(bytes,StandardCharsets.UTF_8),c.getURL().toString());respond(out,200,"application/x-mpegURL",manifest.getBytes(StandardCharsets.UTF_8),head);
   }else{
    StringBuilder h=base(code,type);String len=c.getHeaderField("Content-Length");if(len!=null&&len.matches("[0-9]+"))h.append("Content-Length: ").append(len).append("\r\n");
    for(String key:new String[]{"Content-Range","Accept-Ranges"}){String v=c.getHeaderField(key);if(v!=null&&!v.contains("\r")&&!v.contains("\n"))h.append(key).append(": ").append(v).append("\r\n");}
    out.write(h.append("\r\n").toString().getBytes(StandardCharsets.US_ASCII));
    if(!head){byte[] buf=new byte[32768];while(running&&(n=body.read(buf))!=-1)out.write(buf,0,n);}
   }
  }finally{release(c);}
 }
 public static byte[] readLimited(InputStream in,int cap)throws IOException{ByteArrayOutputStream out=new ByteArrayOutputStream();byte[] b=new byte[8192];int n;while((n=in.read(b))!=-1){if(out.size()+n>cap)throw new IOException("Manifest too large");out.write(b,0,n);}return out.toByteArray();}
 private String register(String base,String ref)throws Exception{URL resolved=new URL(new URL(base),ref);if(!resolved.getProtocol().equals("http")&&!resolved.getProtocol().equals("https"))throw new IOException("Unsupported HLS resource");String id="u/"+UUID.nameUUIDFromBytes(resolved.toString().getBytes(StandardCharsets.UTF_8)).toString();routes.put(id,resolved.toString());return "/"+token+"/"+id;}
 private String rewrite(String text,String base)throws Exception{
  StringBuilder out=new StringBuilder();Pattern p=Pattern.compile("URI=\"([^\"]+)\"");
  for(String line:text.split("\n")){String trimmed=line.trim();if(!trimmed.isEmpty()&&!trimmed.startsWith("#"))out.append(register(base,trimmed));
   else{Matcher m=p.matcher(line);StringBuffer updated=new StringBuffer();while(m.find())m.appendReplacement(updated,Matcher.quoteReplacement("URI=\""+register(base,m.group(1))+"\""));m.appendTail(updated);out.append(updated);}out.append('\n');}
  return out.toString();
 }
 private static String fileMime(String u){String path;try{path=new URL(u).getPath().toLowerCase(Locale.US);}catch(Exception e){path="";}if(path.endsWith(".m3u8"))return "application/x-mpegURL";if(path.endsWith(".ts"))return "video/mp2t";if(path.endsWith(".webm"))return "video/webm";if(path.endsWith(".mkv"))return "video/x-matroska";return "video/mp4";}
 private static StringBuilder base(int status,String type){return new StringBuilder("HTTP/1.1 ").append(status).append(status==200?" OK":status==206?" Partial Content":" Response").append("\r\nContent-Type: ").append(type.replace("\r","").replace("\n","")).append("\r\nAccess-Control-Allow-Origin: *\r\nAccess-Control-Allow-Methods: GET, HEAD, OPTIONS\r\nAccess-Control-Allow-Headers: Range, Content-Type, Accept-Encoding\r\nAccess-Control-Expose-Headers: Content-Length, Content-Range, Accept-Ranges\r\nCache-Control: no-store\r\nConnection: close\r\n");}
 private static void respond(OutputStream out,int code,String type,byte[] data,boolean head)throws IOException{out.write(base(code,type).append("Content-Length: ").append(data.length).append("\r\n\r\n").toString().getBytes(StandardCharsets.US_ASCII));if(!head)out.write(data);out.flush();}
 @Override public void close(){running=false;ts.close();try{if(server!=null)server.close();}catch (Exception ignored) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(ignored); }synchronized(clients){for(Socket s:clients)try{s.close();}catch (Exception ignored) { com.rabie.tv2.core.common.diagnostics.Diag.swallowed(ignored); }clients.clear();}synchronized(upstreams){for(HttpURLConnection c:upstreams)c.disconnect();upstreams.clear();}workers.shutdownNow();routes.clear();}
}
