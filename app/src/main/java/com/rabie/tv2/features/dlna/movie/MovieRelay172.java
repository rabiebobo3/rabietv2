package com.rabie.tv2.features.dlna.movie;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import com.rabie.tv2.core.memory.*;
import com.rabie.tv2.features.dlna.live.*;
import com.rabie.tv2.core.storage.*;
import com.rabie.tv2.domain.sources.*;
import com.rabie.tv2.features.playback.player.*;
import com.rabie.tv2.presentation.adapters.*;

/** Single-resource movie relay. Every start owns a cancellable resource generation. */
public final class MovieRelay172 {
 private static volatile MovieRelaySession191 session;
 private static volatile Entry entry;
 private static final AtomicLong generation = new AtomicLong();
 private static final AtomicLong commandGeneration = new AtomicLong();
 private static final class Entry {
  final String path,source,mime; final long generation;
  Entry(String s,long g){source=s;mime=mime(s);generation=g;path="/movie/"+UUID.randomUUID().toString()+extension(mime);}
 }
 public static String mime(String source) {
  String p;try{p=new URL(source).getPath().toLowerCase(Locale.ROOT);}catch(Exception e){p=source.toLowerCase(Locale.ROOT);}
  if(p.endsWith(".mp4")||p.endsWith(".m4v"))return "video/mp4";
  if(p.endsWith(".mkv"))return "video/x-matroska";
  if(p.endsWith(".ts"))return "video/mp2t";
  if(p.endsWith(".avi"))return "video/x-msvideo";
  if(p.endsWith(".webm"))return "video/webm";
  return "application/octet-stream";
 }
 private static String extension(String m){if(m.equals("video/mp4"))return ".mp4";if(m.equals("video/x-matroska"))return ".mkv";if(m.equals("video/mp2t"))return ".ts";if(m.equals("video/webm"))return ".webm";return ".bin";}
 public static synchronized String prepare(String ip,String source)throws IOException {
  URL u=new URL(source);if(!u.getProtocol().equals("http")&&!u.getProtocol().equals("https"))throw new IOException("Unsupported source scheme");
  shutdownLocked(); long id=generation.incrementAndGet();
  MovieRelaySession191 created=null;
  try {
   created=MovieRelaySession191.start(ip,(owner,socket)->serve(owner,id,socket));
   Entry next=new Entry(source,id);session=created;entry=next;return created.baseUrl()+next.path;
  } catch(IOException|RuntimeException|Error failure){if(created!=null)created.close();entry=null;session=null;throw failure;}
 }
 public static synchronized void shutdown(){shutdownLocked();generation.incrementAndGet();commandGeneration.incrementAndGet();}
 public static long beginCommand(){long ticket=commandGeneration.incrementAndGet();MovieRelaySession191 owner=session;if(owner!=null)owner.cancelCommands();return ticket;}
 public static void cancelCommands(){commandGeneration.incrementAndGet();MovieRelaySession191 owner=session;if(owner!=null)owner.cancelCommands();}
 public static boolean isCurrentCommand(long ticket){return ticket==commandGeneration.get();}
 private static void shutdownLocked(){entry=null;MovieRelaySession191 old=session;session=null;if(old!=null)old.close();}
 private static boolean current(MovieRelaySession191 owner,long id){return owner!=null&&owner==session&&owner.isOpen()&&generation.get()==id;}
 private static String line(InputStream in)throws IOException {ByteArrayOutputStream b=new ByteArrayOutputStream();for(int i=0;i<8192;i++){int c=in.read();if(c<0)break;if(c==10)break;if(c!=13)b.write(c);}return b.toString("ISO-8859-1");}
 private static void reply(OutputStream out,int code,String phrase)throws IOException{out.write(("HTTP/1.1 "+code+" "+phrase+"\r\nConnection: close\r\nContent-Length: 0\r\n\r\n").getBytes(StandardCharsets.ISO_8859_1));out.flush();}
 private static void serve(MovieRelaySession191 owner,long id,Socket socket){HttpURLConnection c=null;InputStream body=null;
  try(Socket s=socket){if(!current(owner,id))return;s.setSoTimeout(15000);InputStream in=s.getInputStream();OutputStream out=s.getOutputStream();String[] first=line(in).split(" ");if(first.length<2){reply(out,400,"Bad Request");return;}
   String method=first[0];boolean head=method.equals("HEAD");if(!head&&!method.equals("GET")){reply(out,405,"Method Not Allowed");return;}
   String range=null;for(int i=0;i<64;i++){String l=line(in);if(l.isEmpty())break;int colon=l.indexOf(':');if(colon>0&&l.substring(0,colon).equalsIgnoreCase("Range"))range=l.substring(colon+1).trim();}
   Entry e=entry;if(!current(owner,id)||e==null||e.generation!=id||!first[1].equals(e.path)){reply(out,404,"Not Found");return;}
   if(range!=null&&!range.matches("bytes=(?:[0-9]+-[0-9]*|-[0-9]+)")){reply(out,400,"Bad Range");return;}
   c=(HttpURLConnection)new URL(e.source).openConnection();if(!owner.track(c))return;c.setRequestMethod(method);c.setConnectTimeout(10000);c.setReadTimeout(15000);c.setInstanceFollowRedirects(true);c.setRequestProperty("User-Agent","Lavf/58.29.100");c.setRequestProperty("Accept-Encoding","identity");if(range!=null)c.setRequestProperty("Range",range);
   int status=c.getResponseCode();if(!current(owner,id))return;if(status!=200&&status!=206&&status!=416){reply(out,502,"Bad Gateway");return;}
   String ct=c.getContentType();if(ct==null||ct.toLowerCase(Locale.ROOT).startsWith("application/octet-stream"))ct=e.mime;
   StringBuilder h=new StringBuilder("HTTP/1.1 "+status+(status==206?" Partial Content":status==416?" Range Not Satisfiable":" OK")+"\r\nConnection: close\r\nCache-Control: no-store\r\nContent-Type: "+safe(ct)+"\r\n");
   for(String name:new String[]{"Content-Length","Content-Range","Accept-Ranges"}){String v=c.getHeaderField(name);if(v!=null)h.append(name).append(": ").append(safe(v)).append("\r\n");}
   h.append("\r\n");out.write(h.toString().getBytes(StandardCharsets.ISO_8859_1));out.flush();
   if(!head&&status!=416&&current(owner,id)){body=c.getInputStream();if(!owner.track(body))return;try{byte[] buf=new byte[32768];int n;while(current(owner,id)&&(n=body.read(buf))!=-1){out.write(buf,0,n);}out.flush();}finally{owner.untrack(body);body.close();body=null;}}
  }catch(Exception ignored){/* cancelled sockets/upstreams are closed by their owning session */}
  finally{if(body!=null){owner.untrack(body);try{body.close();}catch(IOException ignored){}}if(c!=null){owner.untrack(c);c.disconnect();}}
 }
 private static String safe(String s){return s.replace("\r","").replace("\n","");}
 public static final class SoapResult {public final int code;public final String detail;SoapResult(int c,String d){code=c;detail=d;}}
 /** SOAP commands are children of the current relay generation and are interrupted by shutdown/replacement. */
 public static SoapResult post(String ctrl,String service,String action,String body){return post(commandGeneration.get(),ctrl,service,action,body);}
 public static SoapResult post(long ticket,String ctrl,String service,String action,String body){MovieRelaySession191 owner=session;if(owner==null||!owner.isOpen()||ticket!=commandGeneration.get())return new SoapResult(-1,"Cancelled");HttpURLConnection c=null;OutputStream out=null;InputStream in=null;
  try{c=(HttpURLConnection)new URL(ctrl).openConnection();if(!owner.trackCommand(c))return new SoapResult(-1,"Cancelled");if(ticket!=commandGeneration.get()){owner.untrackCommand(c);c.disconnect();return new SoapResult(-1,"Cancelled");}c.setRequestMethod("POST");c.setConnectTimeout(10000);c.setReadTimeout(20000);c.setDoOutput(true);c.setRequestProperty("Connection","close");c.setRequestProperty("Content-Type","text/xml; charset=\"utf-8\"");c.setRequestProperty("SOAPAction","\""+service+"#"+action+"\"");out=c.getOutputStream();if(!owner.trackCommand(out))return new SoapResult(-1,"Cancelled");if(ticket!=commandGeneration.get()){owner.untrackCommand(out);out.close();return new SoapResult(-1,"Cancelled");}try{out.write(body.getBytes(StandardCharsets.UTF_8));}finally{owner.untrackCommand(out);out.close();out=null;}if(!owner.isOpen()||ticket!=commandGeneration.get())return new SoapResult(-1,"Cancelled");int code=c.getResponseCode();if(!owner.isOpen()||ticket!=commandGeneration.get())return new SoapResult(-1,"Cancelled");String detail="HTTP "+code;in=code>=400?c.getErrorStream():c.getInputStream();if(in!=null){if(!owner.trackCommand(in))return new SoapResult(-1,"Cancelled");if(ticket!=commandGeneration.get()){owner.untrackCommand(in);in.close();return new SoapResult(-1,"Cancelled");}try{ByteArrayOutputStream b=new ByteArrayOutputStream();byte[] buf=new byte[1024];int n;while(owner.isOpen()&&ticket==commandGeneration.get()&&b.size()<8192&&(n=in.read(buf,0,Math.min(buf.length,8192-b.size())))>0)b.write(buf,0,n);if(!owner.isOpen()||ticket!=commandGeneration.get())return new SoapResult(-1,"Cancelled");java.util.regex.Matcher m=java.util.regex.Pattern.compile("<(?:[A-Za-z0-9_]+:)?errorCode>\\s*(\\d+)\\s*</").matcher(b.toString("UTF-8"));if(m.find())detail+=" / UPnP "+m.group(1);}finally{owner.untrackCommand(in);in.close();in=null;}}return new SoapResult(code,detail);
  }catch(Exception e){return new SoapResult(-1,e.getClass().getSimpleName());}finally{if(in!=null){owner.untrackCommand(in);try{in.close();}catch(IOException ignored){}}if(out!=null){owner.untrackCommand(out);try{out.close();}catch(IOException ignored){}}if(c!=null){owner.untrackCommand(c);c.disconnect();}}}
}
