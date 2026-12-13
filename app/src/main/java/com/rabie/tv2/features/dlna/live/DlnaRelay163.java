package com.rabie.tv2.features.dlna.live;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.regex.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;
import com.rabie.tv2.core.memory.*;
import com.rabie.tv2.features.dlna.control.DlnaControl161;
import com.rabie.tv2.features.main.runtime.*;
import com.rabie.tv2.core.diagnostics.Diag;
import com.rabie.tv2.core.storage.*;
import com.rabie.tv2.domain.sources.*;
import com.rabie.tv2.presentation.adapters.*;

/** DLNA-only HTTP file relay. Does not transcode or touch Google Cast/legacy live HLS. */
public final class DlnaRelay163 implements Closeable {
 public interface Events { void event(String value); }
 private static final class Source {
  final String url,mime; final Map<String,String> headers; final AtomicLong bytes=new AtomicLong();
  Source(String u,String m,Map<String,String> h){url=u;mime=m;headers=new HashMap<>(h);}
 }
 private final Map<String,Source> routes=Collections.synchronizedMap(new LinkedHashMap<String,Source>());
 private final Set<Socket> clients=Collections.synchronizedSet(new HashSet<Socket>());
 private final Set<HttpURLConnection> upstreams=Collections.synchronizedSet(new HashSet<HttpURLConnection>());
 private final ThreadPoolExecutor workers=new ThreadPoolExecutor(0,6,20,TimeUnit.SECONDS,new SynchronousQueue<Runnable>());
 private final Events events;
 private final AtomicLong mediaBytes=new AtomicLong();
 public long mediaBytes(){return mediaBytes.get();}
 private ServerSocket server;private volatile boolean running;
 public DlnaRelay163(Events events){this.events=events;}
 public synchronized int start() throws IOException {
  if(running)return server.getLocalPort();
  server=new ServerSocket();server.bind(new InetSocketAddress("0.0.0.0",0));running=true;
  Thread accept=new Thread(()->{while(running){try{
   Socket s=server.accept();clients.add(s);
   try{workers.execute(()->{try{serve(s);}catch(Exception e){event("MEDIA_"+DlnaControl161.classify(e));}finally{clients.remove(s);try{s.close();}catch (Exception ignored) { com.rabie.tv2.core.diagnostics.Diag.swallowed(ignored); }}});}
   catch(RejectedExecutionException e){clients.remove(s);s.close();event("MEDIA_BUSY");}
  }catch(IOException e){break;}}},"DLNA163-accept");accept.setDaemon(true);accept.start();return server.getLocalPort();
 }
 public boolean isRunning(){return running;}
 public int port(){return server==null?0:server.getLocalPort();}
 public String register(String url,String mime,Map<String,String> headers) throws Exception {
  URL u=new URL(url);if(!http(u))throw new IOException("Unsupported scheme");
  synchronized(routes){for(Map.Entry<String,Source> entry:routes.entrySet()){Source x=entry.getValue();if(x.url.equals(url)&&x.mime.equals(mime)&&x.headers.equals(headers))return entry.getKey();}}
  String path="/media/"+UUID.randomUUID();
  synchronized(routes){while(routes.size()>=2048)routes.remove(routes.keySet().iterator().next());routes.put(path,new Source(url,mime,headers));}
  return path;
 }
 public long bytes(String path){Source s=routes.get(path);return s==null?0:s.bytes.get();}
 private void event(String v){if(events!=null)try{events.event(v);}catch (Exception ignored) { com.rabie.tv2.core.diagnostics.Diag.swallowed(ignored); }}
 private static boolean http(URL u){return u.getProtocol().equalsIgnoreCase("http")||u.getProtocol().equalsIgnoreCase("https");}
 static boolean sameOrigin(URL a,URL b){return a.getProtocol().equalsIgnoreCase(b.getProtocol())&&a.getHost().equalsIgnoreCase(b.getHost())&&effectivePort(a)==effectivePort(b);}
 private static int effectivePort(URL u){return u.getPort()<0?u.getDefaultPort():u.getPort();}
 private HttpURLConnection open(Source src,String method,String range) throws Exception {
  URL origin=new URL(src.url),target=origin;
  for(int i=0;i<6;i++){
   if(!http(target))throw new IOException("Unsupported redirect");
   HttpURLConnection c=(HttpURLConnection)target.openConnection();upstreams.add(c);
   try{
    c.setRequestMethod(method);c.setConnectTimeout(7000);c.setReadTimeout(12000);c.setInstanceFollowRedirects(false);
    c.setRequestProperty("Accept-Encoding","identity");c.setRequestProperty("Connection","close");
    for(Map.Entry<String,String> h:src.headers.entrySet()){
     String key=h.getKey();if(key==null||h.getValue()==null||key.matches(".*[\\r\\n].*")||h.getValue().matches("(?s).*[\\r\\n].*"))continue;
     if(sameOrigin(origin,target)||key.equalsIgnoreCase("User-Agent")||key.equalsIgnoreCase("Accept"))c.setRequestProperty(key,h.getValue());
    }
    if(range!=null)c.setRequestProperty("Range",range);
    int code=c.getResponseCode();
    if(code==301||code==302||code==303||code==307||code==308){String loc=c.getHeaderField("Location");release(c);if(loc==null)throw new IOException("Missing redirect");target=new URL(target,loc);continue;}
    return c;
   }catch(Exception e){release(c);throw e;}
  }throw new IOException("Redirect limit");
 }
 private void release(HttpURLConnection c){if(c!=null){upstreams.remove(c);c.disconnect();}}
 private static String safe(String s){return s==null?"":s.replace("\r","").replace("\n","");}
 private static void small(OutputStream out,int status,boolean head) throws IOException {
  out.write(("HTTP/1.1 "+status+" Response\r\nContent-Length: 0\r\nConnection: close\r\n\r\n").getBytes(StandardCharsets.US_ASCII));out.flush();
 }
 private void serve(Socket socket) throws Exception {
  socket.setSoTimeout(7000);InputStream in=socket.getInputStream();ByteArrayOutputStream request=new ByteArrayOutputStream();int state=0;
  while(request.size()<16384){int v=in.read();if(v<0)return;request.write(v);state=(state==0&&v==13)?1:(state==1&&v==10)?2:(state==2&&v==13)?3:(state==3&&v==10)?4:0;if(state==4)break;}
  OutputStream out=socket.getOutputStream();if(state!=4){small(out,431,false);return;}
  String[] lines=new String(request.toByteArray(),StandardCharsets.US_ASCII).split("\r\n");String[] first=lines[0].split(" ");if(first.length!=3){small(out,400,false);return;}
  String method=first[0];boolean head=method.equals("HEAD");
  if(!method.equals("GET")&&!head){small(out,405,false);return;}
  Source src=routes.get(first[1]);if(src==null){small(out,404,head);return;}
  String range=null;
  for(int i=1;i<lines.length;i++){int colon=lines[i].indexOf(':');if(colon>0&&lines[i].substring(0,colon).equalsIgnoreCase("Range"))range=lines[i].substring(colon+1).trim();}
  if(range!=null&&!range.matches("bytes=(?:[0-9]+-[0-9]*|-[0-9]+)")){small(out,416,head);return;}
  event("MEDIA_"+method+"_START");HttpURLConnection c=null;boolean sentHeaders=false;
  try{
   c=open(src,method,range);int status=c.getResponseCode();boolean headFallback=false;
   if(head&&(status==405||status==501)){release(c);c=open(src,"GET",range==null?"bytes=0-0":range);status=c.getResponseCode();headFallback=range==null;}
   String length=c.getHeaderField("Content-Length"),contentRange=c.getHeaderField("Content-Range");
   if(headFallback&&status==206&&contentRange!=null&&contentRange.matches("bytes [0-9]+-[0-9]+/[0-9]+")){length=contentRange.substring(contentRange.indexOf('/')+1);contentRange=null;status=200;}
   String mime=c.getHeaderField("Content-Type");if(mime==null||mime.isEmpty())mime=src.mime;
   boolean playlist=status==200&&(mime.toLowerCase(Locale.ROOT).contains("mpegurl")||src.mime.toLowerCase(Locale.ROOT).contains("mpegurl"));
   byte[] manifest=null;
   if(playlist&&!head){
    try(InputStream stream=c.getInputStream();ByteArrayOutputStream data=new ByteArrayOutputStream()){
     byte[] buffer=new byte[8192];int n;while((n=stream.read(buffer))!=-1){if(data.size()+n>1048576)throw new IOException("Manifest limit");data.write(buffer,0,n);}
     String text=new String(data.toByteArray(),StandardCharsets.UTF_8);if(!text.startsWith("#EXTM3U")&&!text.startsWith("\ufeff#EXTM3U"))throw new IOException("Invalid manifest");
     String host=socket.getLocalAddress().getHostAddress();String base="http://"+host+":"+port();
     manifest=rewriteManifest(text,c.getURL(),src,base).getBytes(StandardCharsets.UTF_8);length=Integer.toString(manifest.length);contentRange=null;
    }
   }
   if(playlist){mime="application/vnd.apple.mpegurl";if(head)length=null;}
   boolean ranges="bytes".equalsIgnoreCase(c.getHeaderField("Accept-Ranges"))||status==206;
   StringBuilder headers=new StringBuilder("HTTP/1.1 ").append(status).append(" Response\r\nContent-Type: ").append(safe(mime)).append("\r\nConnection: close\r\nCache-Control: no-store\r\ntransferMode.dlna.org: Streaming\r\n");
   if(length!=null&&length.matches("[0-9]+"))headers.append("Content-Length: ").append(length).append("\r\n");
   if(contentRange!=null)headers.append("Content-Range: ").append(safe(contentRange)).append("\r\n");
   if(ranges)headers.append("Accept-Ranges: bytes\r\n");
   headers.append("contentFeatures.dlna.org: DLNA.ORG_OP=").append(ranges?"01":"00").append(";DLNA.ORG_CI=0\r\n\r\n");
   sentHeaders=true;out.write(headers.toString().getBytes(StandardCharsets.UTF_8));out.flush();event("MEDIA_"+method+"_HTTP_"+status);
   if(manifest!=null){out.write(manifest);out.flush();event("MEDIA_MANIFEST_SENT");}
   else if(!head){InputStream body=status>=400?c.getErrorStream():c.getInputStream();if(body!=null)try(InputStream stream=body){byte[] buf=new byte[32768];int n;boolean notified=false;while(running&&(n=stream.read(buf))!=-1){out.write(buf,0,n);src.bytes.addAndGet(n);if(status>=200&&status<300)mediaBytes.addAndGet(n);if(!notified){event("MEDIA_BYTES_STARTED");notified=true;}}out.flush();}}
  }catch(Exception e){event("MEDIA_"+DlnaControl161.classify(e));if(!sentHeaders)small(out,502,head);else throw e;}
  finally{release(c);}
 }
 private String child(String value,URL parent,Source src,String base)throws Exception{
  URL target=new URL(parent,value);if(!http(target))throw new IOException("Unsupported manifest URI");
  Map<String,String> headers=new HashMap<>();URL origin=new URL(src.url);
  for(Map.Entry<String,String> h:src.headers.entrySet())if(sameOrigin(origin,target)||h.getKey().equalsIgnoreCase("User-Agent")||h.getKey().equalsIgnoreCase("Accept"))headers.put(h.getKey(),h.getValue());
  String path=target.getPath().toLowerCase(Locale.ROOT);String mime=path.endsWith(".m3u8")?"application/vnd.apple.mpegurl":path.endsWith(".ts")?"video/mp2t":"application/octet-stream";
  return base+register(target.toString(),mime,headers);
 }
 private String rewriteManifest(String text,URL parent,Source src,String base)throws Exception{
  StringBuilder out=new StringBuilder();
  for(String line:text.split("\n",-1)){
   String t=line.trim();
   if(!t.isEmpty()&&!t.startsWith("#"))out.append(child(t,parent,src,base));
   else if(t.startsWith("#")){
    Matcher m=Pattern.compile("URI=\"([^\"]+)\"").matcher(line);StringBuffer b=new StringBuffer();
    while(m.find())m.appendReplacement(b,Matcher.quoteReplacement("URI=\""+child(m.group(1),parent,src,base)+"\""));m.appendTail(b);out.append(b);
   }else out.append(line);
   out.append('\n');
  }return out.toString();
 }
 @Override public synchronized void close(){running=false;try{if(server!=null)server.close();}catch (Exception ignored) { com.rabie.tv2.core.diagnostics.Diag.swallowed(ignored); }
  synchronized(clients){for(Socket s:clients)try{s.close();}catch (Exception ignored) { com.rabie.tv2.core.diagnostics.Diag.swallowed(ignored); }clients.clear();}
  synchronized(upstreams){for(HttpURLConnection c:upstreams)c.disconnect();upstreams.clear();}
  workers.shutdownNow();routes.clear();
 }
}
