package com.rabie.tv2.features.dlna.movie;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;
import com.rabie.tv2.core.memory.*;
import com.rabie.tv2.features.dlna.live.*;
import com.rabie.tv2.core.diagnostics.Diag;
import com.rabie.tv2.core.storage.*;
import com.rabie.tv2.domain.account.*;
import com.rabie.tv2.domain.sources.*;
import com.rabie.tv2.features.playback.player.*;
import com.rabie.tv2.presentation.adapters.*;

/** Movie file relay only. Does not remux or claim a raw MP4 is MPEG-TS. */
public final class MovieRelay174 {
 private static volatile MovieRelaySession191 session;
 private static final AtomicLong generation = new AtomicLong();
 private static final AtomicLong commandGeneration = new AtomicLong();
 private static final java.util.concurrent.ConcurrentHashMap<String,Entry> entries = new java.util.concurrent.ConcurrentHashMap<>();
 private static final java.util.concurrent.ConcurrentHashMap<String,Long> entryGenerations = new java.util.concurrent.ConcurrentHashMap<>();
 private static final java.util.concurrent.ConcurrentHashMap<Long,Set<HttpURLConnection>> probes = new java.util.concurrent.ConcurrentHashMap<>();
 private static final Object probeLock = new Object();
 private static volatile String localBase;
 public static final class Entry {
 public final String path,source,mime; public final long size; public final boolean range;
 final Map<String,String> headers; final String credentialOrigin;
 Entry(String s,String m,long n,boolean r,Map<String,String> h,String origin){source=s;mime=m;size=n;range=r;headers=h;credentialOrigin=origin;path="/movie/"+UUID.randomUUID().toString()+extension(m);}
 public String url(){return localBase+path;}
 }
 private static String origin(URL u){return u.getProtocol()+"://"+u.getHost().toLowerCase(Locale.ROOT)+":"+(u.getPort()<0?u.getDefaultPort():u.getPort());}
 private static HttpURLConnection open(MovieRelaySession191 owner,String source,String method,String range,Map<String,String> headers,String credentialOrigin)throws IOException { return open(owner,source,method,range,headers,credentialOrigin,-1L); }
 private static HttpURLConnection open(MovieRelaySession191 owner,String source,String method,String range,Map<String,String> headers,String credentialOrigin,long probeTicket)throws IOException {
  URL u=new URL(source);
  for(int hop=0;hop<6;hop++){
   if(!u.getProtocol().equals("http")&&!u.getProtocol().equals("https"))throw new IOException("Unsupported scheme");
   HttpURLConnection c=(HttpURLConnection)u.openConnection();if(owner!=null&&!owner.track(c))throw new IOException("Relay cancelled");if(probeTicket>=0&&!trackProbe(probeTicket,c))throw new IOException("Probe cancelled");boolean keep=false;
   try {
    c.setRequestMethod(method);c.setConnectTimeout(10000);c.setReadTimeout(20000);c.setInstanceFollowRedirects(false);c.setRequestProperty("Accept-Encoding","identity");
    for(Map.Entry<String,String> h:headers.entrySet()){
     String k=h.getKey().toLowerCase(Locale.ROOT);
     if(k.equals("user-agent")||k.equals("accept")||k.equals("accept-language")||origin(u).equals(credentialOrigin))c.setRequestProperty(h.getKey(),h.getValue());
    }
    if(range!=null)c.setRequestProperty("Range",range);
    int status=c.getResponseCode();if(owner!=null&&!owner.isOpen())throw new IOException("Relay cancelled");
    if(status==301||status==302||status==303||status==307||status==308){String loc=c.getHeaderField("Location");if(loc==null)throw new IOException("Redirect without location");URL next=new URL(u,loc);if(u.getProtocol().equals("https")&&next.getProtocol().equals("http"))throw new IOException("TLS downgrade blocked");u=next;continue;}
    keep=true;return c;
   } finally {
    if(!keep){if(owner!=null)owner.untrack(c);if(probeTicket>=0)untrackProbe(probeTicket,c);c.disconnect();}
   }
  }
  throw new IOException("Too many redirects");
 }
 private static boolean trackProbe(long ticket,HttpURLConnection connection){
  boolean accepted;
  synchronized(probeLock){
   accepted=ticket==commandGeneration.get();
   if(accepted){
    Set<HttpURLConnection> set=probes.get(ticket);
    if(set==null){set=Collections.newSetFromMap(new ConcurrentHashMap<HttpURLConnection,Boolean>());probes.put(ticket,set);}
    set.add(connection);
   }
  }
  if(!accepted)connection.disconnect();
  return accepted;
 }
 private static void untrackProbe(long ticket,HttpURLConnection connection){
  synchronized(probeLock){
   Set<HttpURLConnection> set=probes.get(ticket);
   if(set!=null){set.remove(connection);if(set.isEmpty())probes.remove(ticket,set);}
  }
 }
 /** Revoke only tickets that are no longer current; a probe for the replacement ticket
  * may start concurrently with cleanup and must not be swept up with its predecessor. */
 private static void cancelProbes(){
  ArrayList<HttpURLConnection> cancelled=new ArrayList<>();
  synchronized(probeLock){
   long current=commandGeneration.get();
   for(Map.Entry<Long,Set<HttpURLConnection>> entry:probes.entrySet()){
    if(entry.getKey()!=current && probes.remove(entry.getKey(),entry.getValue()))cancelled.addAll(entry.getValue());
   }
  }
  for(HttpURLConnection c:cancelled)c.disconnect();
 }
 public static Entry probe(String source,Map<String,String> input)throws IOException{return probe(commandGeneration.get(),source,input);}
 public static Entry probe(long ticket,String source,Map<String,String> input)throws IOException {
  if(ticket!=commandGeneration.get())throw new IOException("Probe cancelled");
  Map<String,String> h=new HashMap<>();h.put("User-Agent","Mozilla/5.0");h.put("Accept","*/*");
  for(Map.Entry<String,String> x:input.entrySet())if(Arrays.asList("user-agent","accept","accept-language","x-user-agent","cookie","authorization","referer").contains(x.getKey().toLowerCase(Locale.ROOT))&&!x.getValue().contains("\r")&&!x.getValue().contains("\n"))h.put(x.getKey(),x.getValue());
  String authOrigin=origin(new URL(source));HttpURLConnection c=open(null,source,"GET","bytes=0-1023",h,authOrigin,ticket);
  try {if(ticket!=commandGeneration.get())throw new IOException("Probe cancelled");int status=c.getResponseCode();if(ticket!=commandGeneration.get())throw new IOException("Probe cancelled");if(status!=200&&status!=206)throw new IOException("Source HTTP "+status);
   String m=c.getContentType();if(m!=null)m=m.split(";",2)[0].trim();m=contentType(m,mime(source));
   byte[] prefix=new byte[1024];int used=0;try(InputStream in=c.getInputStream()){int n;while(ticket==commandGeneration.get()&&used<prefix.length&&(n=in.read(prefix,used,prefix.length-used))>0)used+=n;}
   if(ticket!=commandGeneration.get())throw new IOException("Probe cancelled");
   if(used>=7&&new String(prefix,0,Math.min(used,64),StandardCharsets.UTF_8).trim().startsWith("#EXTM3U"))m="application/vnd.apple.mpegurl";
   else if(used>=8&&prefix[4]=='f'&&prefix[5]=='t'&&prefix[6]=='y'&&prefix[7]=='p')m="video/mp4";
   else if(used>=4&&(prefix[0]&255)==0x1a&&(prefix[1]&255)==0x45&&(prefix[2]&255)==0xdf&&(prefix[3]&255)==0xa3&&m.equals("application/octet-stream"))m="video/x-matroska";
   long size=-1;try {String cr=c.getHeaderField("Content-Range");if(cr!=null)size=Long.parseLong(cr.substring(cr.lastIndexOf('/')+1));else if(status==200&&c.getHeaderField("Content-Length")!=null)size=Long.parseLong(c.getHeaderField("Content-Length"));}catch (Exception ignored) { com.rabie.tv2.core.diagnostics.Diag.swallowed(ignored); }
   if(ticket!=commandGeneration.get())throw new IOException("Probe cancelled");return new Entry(source,m,size,status==206,Collections.unmodifiableMap(h),authOrigin);
  }finally{untrackProbe(ticket,c);c.disconnect();}
 }

 public static String features(boolean range) {return "DLNA.ORG_OP="+(range?"01":"00")+";DLNA.ORG_CI=0;DLNA.ORG_FLAGS=01700000000000000000000000000000";}
 public static String contentType(String upstream,String fallback) {
  if(upstream==null||upstream.trim().isEmpty())return fallback;
  String type=upstream.split(";",2)[0].trim().toLowerCase(Locale.ROOT);
  // Never turn an MP4 into a TS just because the upstream label is text.
  // Unlike Castify's text fallback, retain the inspected container identity.
  if(type.equals("application/octet-stream")||type.startsWith("text/"))return fallback;
  if(type.equals("video/mkv"))return "video/x-matroska";
  if(type.equals("video/x-m4v"))return "video/mp4";
  return type;
 }
 private static String dlnaHeaders(boolean range) {return "transferMode.dlna.org: Streaming\r\ncontentFeatures.dlna.org: "+features(range)+"\r\n";}
 public static String mime(String source) {
  String p;try{p=new URL(source).getPath().toLowerCase(Locale.ROOT);}catch(Exception e){p=source.toLowerCase(Locale.ROOT);}
  if(p.endsWith(".m3u8"))return "application/vnd.apple.mpegurl";
  if(p.endsWith(".mp4")||p.endsWith(".m4v"))return "video/mp4";
  if(p.endsWith(".mkv"))return "video/x-matroska";
  if(p.endsWith(".ts"))return "video/mp2t";
  if(p.endsWith(".avi"))return "video/x-msvideo";
  if(p.endsWith(".webm"))return "video/webm";
  return "application/octet-stream";
 }
 private static String extension(String m){if(m.contains("mpegurl"))return ".m3u8";if(m.equals("video/mp4"))return ".mp4";if(m.equals("video/x-matroska"))return ".mkv";if(m.equals("video/mp2t"))return ".ts";if(m.equals("video/webm"))return ".webm";return ".bin";}
 public static synchronized String prepare(String ip,Entry prepared)throws IOException {
  URL u=new URL(prepared.source);if(!u.getProtocol().equals("http")&&!u.getProtocol().equals("https"))throw new IOException("Unsupported source scheme");
  shutdownLocked();long id=generation.incrementAndGet();MovieRelaySession191 created=null;
  try{created=MovieRelaySession191.start(ip,(owner,socket)->serve(owner,id,socket));localBase=created.baseUrl();session=created;entries.clear();entryGenerations.clear();entries.put(prepared.path,prepared);entryGenerations.put(prepared.path,id);return prepared.url();}
  catch(IOException|RuntimeException|Error failure){if(created!=null)created.close();session=null;localBase=null;entries.clear();entryGenerations.clear();throw failure;}
 }
 public static synchronized void shutdown(){shutdownLocked();generation.incrementAndGet();commandGeneration.incrementAndGet();cancelProbes();}
 public static long beginCommand(){long ticket=commandGeneration.incrementAndGet();cancelProbes();MovieRelaySession191 owner=session;if(owner!=null)owner.cancelCommands();return ticket;}
 public static void cancelCommands(){commandGeneration.incrementAndGet();cancelProbes();MovieRelaySession191 owner=session;if(owner!=null)owner.cancelCommands();}
 public static boolean isCurrentCommand(long ticket){return ticket==commandGeneration.get();}
 private static void shutdownLocked(){entries.clear();entryGenerations.clear();MovieRelaySession191 old=session;session=null;localBase=null;if(old!=null)old.close();}
 private static boolean current(MovieRelaySession191 owner,long id){return owner!=null&&owner==session&&owner.isOpen()&&generation.get()==id;}
 private static String line(InputStream in)throws IOException {ByteArrayOutputStream b=new ByteArrayOutputStream();for(int i=0;i<8192;i++){int c=in.read();if(c<0)break;if(c==10)break;if(c!=13)b.write(c);}return b.toString("ISO-8859-1");}
 private static void reply(OutputStream out,int code,String phrase)throws IOException{out.write(("HTTP/1.1 "+code+" "+phrase+"\r\nConnection: close\r\nContent-Length: 0\r\n\r\n").getBytes(StandardCharsets.ISO_8859_1));out.flush();}
 private static void serve(MovieRelaySession191 owner,long id,Socket socket){HttpURLConnection c=null;InputStream body=null;
  try(Socket s=socket){if(!current(owner,id))return;s.setSoTimeout(15000);InputStream in=s.getInputStream();OutputStream out=s.getOutputStream();String[] first=line(in).split(" ");if(first.length<2){reply(out,400,"Bad Request");return;}
   String method=first[0];boolean head=method.equals("HEAD");if(!head&&!method.equals("GET")){reply(out,405,"Method Not Allowed");return;}
   String range=null;for(int i=0;i<64;i++){String l=line(in);if(l.isEmpty())break;int colon=l.indexOf(':');if(colon>0&&l.substring(0,colon).equalsIgnoreCase("Range"))range=l.substring(colon+1).trim();}
   Entry e=entries.get(first[1]);if(!current(owner,id)||e==null||!Long.valueOf(id).equals(entryGenerations.get(first[1]))){reply(out,404,"Not Found");return;}
   if(range!=null&&!range.matches("bytes=(?:[0-9]+-[0-9]*|-[0-9]+)")){reply(out,400,"Bad Range");return;}
   c=open(owner,e.source,method,range,e.headers,e.credentialOrigin);if(!current(owner,id))return;
   int status=c.getResponseCode();if(status!=200&&status!=206&&status!=416){reply(out,502,"Bad Gateway");return;}
   String ct=contentType(c.getContentType(),e.mime);
   if(ct.toLowerCase(Locale.ROOT).contains("mpegurl")||e.mime.contains("mpegurl")){
    if(head){out.write(("HTTP/1.1 200 OK\r\nContent-Type: application/vnd.apple.mpegurl\r\nConnection: close\r\n"+dlnaHeaders(false)+"\r\n").getBytes(StandardCharsets.ISO_8859_1));return;}
    ByteArrayOutputStream pl=new ByteArrayOutputStream();body=c.getInputStream();if(!owner.track(body))return;try{byte[] buf=new byte[4096];int n;while(current(owner,id)&&(n=body.read(buf))>0){if(pl.size()+n>2097152)throw new IOException("Playlist too large");pl.write(buf,0,n);}}finally{owner.untrack(body);body.close();body=null;}
    if(!current(owner,id))return;String text=pl.toString("UTF-8");StringBuilder rewrite=new StringBuilder();URL base=c.getURL();
    for(String l:text.split("\n",-1)){
     if(l.trim().startsWith("#")){java.util.regex.Matcher m=java.util.regex.Pattern.compile("URI=\"([^\"]+)\"").matcher(l);StringBuffer sb=new StringBuffer();while(m.find()){String child=child(owner,id,e,new URL(base,m.group(1)).toString());m.appendReplacement(sb,java.util.regex.Matcher.quoteReplacement("URI=\""+child+"\""));}m.appendTail(sb);rewrite.append(sb);}
     else if(!l.trim().isEmpty())rewrite.append(child(owner,id,e,new URL(base,l.trim()).toString()));
     rewrite.append("\n");
    }
    if(!current(owner,id))return;byte[] bytes=rewrite.toString().getBytes(StandardCharsets.UTF_8);out.write(("HTTP/1.1 200 OK\r\nContent-Type: application/vnd.apple.mpegurl\r\nContent-Length: "+bytes.length+"\r\nConnection: close\r\n"+dlnaHeaders(false)+"\r\n").getBytes(StandardCharsets.ISO_8859_1));out.write(bytes);out.flush();return;
   }
   StringBuilder h=new StringBuilder("HTTP/1.1 "+status+(status==206?" Partial Content":status==416?" Range Not Satisfiable":" OK")+"\r\nConnection: close\r\nCache-Control: no-store\r\nContent-Type: "+safe(ct)+"\r\n");
   h.append(dlnaHeaders(status==206 || (e.range && "bytes".equalsIgnoreCase(c.getHeaderField("Accept-Ranges")))));
   for(String name:new String[]{"Content-Length","Content-Range","Accept-Ranges"}){String v=c.getHeaderField(name);if(v!=null)h.append(name).append(": ").append(safe(v)).append("\r\n");}
   h.append("\r\n");out.write(h.toString().getBytes(StandardCharsets.ISO_8859_1));out.flush();
   if(!head&&status!=416&&current(owner,id)){body=c.getInputStream();if(!owner.track(body))return;try{byte[] buf=new byte[32768];int n;while(current(owner,id)&&(n=body.read(buf))!=-1)out.write(buf,0,n);out.flush();}finally{owner.untrack(body);body.close();body=null;}}
  }catch(Exception ignored){/* session close actively interrupts client and upstream reads */}
  finally{if(body!=null){owner.untrack(body);try{body.close();}catch(IOException ignored){}}if(c!=null){owner.untrack(c);c.disconnect();}}
 }
 private static synchronized String child(MovieRelaySession191 owner,long id,Entry parent,String source)throws IOException {
  if(!current(owner,id))throw new IOException("Relay replaced");if(entries.size()>4096)throw new IOException("Playlist item limit");
  Entry e=new Entry(source,mime(source),-1,false,parent.headers,parent.credentialOrigin);if(!current(owner,id))throw new IOException("Relay replaced");entries.put(e.path,e);entryGenerations.put(e.path,id);return localBase+e.path;
 }
 private static String safe(String s){return s.replace("\r","").replace("\n","");}
 public static final class SoapResult {public final int code;public final String detail;SoapResult(int c,String d){code=c;detail=d;}}
 public static SoapResult post(String ctrl,String service,String action,String body){return post(commandGeneration.get(),ctrl,service,action,body);}
 public static SoapResult post(long ticket,String ctrl,String service,String action,String body){MovieRelaySession191 owner=session;long id=generation.get();if(!current(owner,id)||ticket!=commandGeneration.get())return new SoapResult(-1,"No active movie relay session");HttpURLConnection c=null;OutputStream out=null;InputStream in=null;try{
  c=(HttpURLConnection)new URL(ctrl).openConnection();if(!owner.trackCommand(c))return new SoapResult(-1,"Cancelled");if(ticket!=commandGeneration.get()){owner.untrackCommand(c);c.disconnect();return new SoapResult(-1,"Cancelled");}c.setRequestMethod("POST");c.setConnectTimeout(10000);c.setReadTimeout(20000);c.setDoOutput(true);c.setRequestProperty("Connection","close");c.setRequestProperty("Content-Type","text/xml; charset=\"utf-8\"");c.setRequestProperty("SOAPAction","\""+service+"#"+action+"\"");out=c.getOutputStream();if(!owner.trackCommand(out))return new SoapResult(-1,"Cancelled");if(ticket!=commandGeneration.get()){owner.untrackCommand(out);out.close();return new SoapResult(-1,"Cancelled");}try{out.write(body.getBytes(StandardCharsets.UTF_8));}finally{owner.untrackCommand(out);out.close();out=null;}if(!current(owner,id)||ticket!=commandGeneration.get())return new SoapResult(-1,"Cancelled");int code=c.getResponseCode();if(!owner.isOpen()||ticket!=commandGeneration.get())return new SoapResult(-1,"Cancelled");String detail="HTTP "+code;in=code>=400?c.getErrorStream():c.getInputStream();if(in!=null){if(!owner.trackCommand(in))return new SoapResult(-1,"Cancelled");if(ticket!=commandGeneration.get()){owner.untrackCommand(in);in.close();return new SoapResult(-1,"Cancelled");}try{ByteArrayOutputStream b=new ByteArrayOutputStream();byte[] buf=new byte[1024];int n;while(current(owner,id)&&ticket==commandGeneration.get()&&b.size()<8192&&(n=in.read(buf,0,Math.min(buf.length,8192-b.size())))>0)b.write(buf,0,n);if(!current(owner,id)||ticket!=commandGeneration.get())return new SoapResult(-1,"Cancelled");java.util.regex.Matcher m=java.util.regex.Pattern.compile("<(?:[A-Za-z0-9_]+:)?errorCode>\\s*(\\d+)\\s*</").matcher(b.toString("UTF-8"));if(m.find())detail+=" / UPnP "+m.group(1);}finally{owner.untrackCommand(in);in.close();in=null;}}return new SoapResult(code,detail);
 }catch(Exception e){return new SoapResult(-1,e.getClass().getSimpleName());}finally{if(in!=null){owner.untrackCommand(in);try{in.close();}catch(IOException ignored){}}if(out!=null){owner.untrackCommand(out);try{out.close();}catch(IOException ignored){}}if(c!=null){owner.untrackCommand(c);c.disconnect();}}}
}
