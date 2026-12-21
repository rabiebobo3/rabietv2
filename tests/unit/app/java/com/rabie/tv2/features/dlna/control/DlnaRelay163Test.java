package com.rabie.tv2.features.dlna.control;
import org.junit.*;
import static org.junit.Assert.*;
import java.net.*;import java.io.*;import java.util.*;import java.nio.charset.StandardCharsets;import java.util.concurrent.atomic.*;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Document;
import org.xml.sax.InputSource;
import com.rabie.tv2.core.common.memory.*;
import com.rabie.tv2.features.dlna.control.DlnaControl161;
import com.rabie.tv2.features.dlna.control.DlnaSoap163;
import com.rabie.tv2.features.dlna.live.DlnaRelay163;
import com.rabie.tv2.features.main.runtime.*;
import com.rabie.tv2.core.storage.*;
import com.rabie.tv2.features.sources.m3u.*;
import com.rabie.tv2.presentation.adapters.*;

public class DlnaRelay163Test {
 interface Handler {void handle(Exchange e)throws Exception;}
 static class Exchange {
  String method,path;byte[] body;Map<String,String> headers=new HashMap<>();Socket socket;
  Exchange(Socket socket)throws Exception{
   this.socket=socket;socket.setSoTimeout(3000);InputStream input=socket.getInputStream();ByteArrayOutputStream h=new ByteArrayOutputStream();int state=0,v;
   while((v=input.read())!=-1){h.write(v);state=(state==0&&v==13)?1:(state==1&&v==10)?2:(state==2&&v==13)?3:(state==3&&v==10)?4:0;if(state==4)break;}
   String[] lines=new String(h.toByteArray(),StandardCharsets.US_ASCII).split("\r\n");String[] first=lines[0].split(" ");method=first[0];path=first[1];
   for(int i=1;i<lines.length;i++){int c=lines[i].indexOf(':');if(c>0)headers.put(lines[i].substring(0,c).toLowerCase(Locale.ROOT),lines[i].substring(c+1).trim());}
   int length=Integer.parseInt(headers.getOrDefault("content-length","0"));body=new byte[length];for(int i=0;i<length;i++){int x=input.read();if(x<0)throw new EOFException();body[i]=(byte)x;}
  }
  void reply(int status,Map<String,String> headers,byte[] body)throws Exception{OutputStream o=socket.getOutputStream();StringBuilder s=new StringBuilder("HTTP/1.1 "+status+" Test\r\nConnection: close\r\n");for(Map.Entry<String,String> h:headers.entrySet())s.append(h.getKey()).append(": ").append(h.getValue()).append("\r\n");o.write(s.append("\r\n").toString().getBytes(StandardCharsets.US_ASCII));if(!method.equals("HEAD"))o.write(body);o.flush();}
 }
 static class Fixture implements AutoCloseable {
  ServerSocket server;volatile Throwable error;Handler handler;
  Fixture(Handler h)throws Exception{handler=h;server=new ServerSocket(0,5,InetAddress.getByName("127.0.0.1"));Thread t=new Thread(()->{while(!server.isClosed())try{Socket s=server.accept();Thread w=new Thread(()->{try(Socket sock=s){handler.handle(new Exchange(sock));}catch(Throwable e){error=e;}});w.setDaemon(true);w.start();}catch(IOException e){break;}});t.setDaemon(true);t.start();}
  String url(){return "http://127.0.0.1:"+server.getLocalPort();}
  public void close()throws Exception{server.close();if(error!=null)throw new AssertionError(error);}
 }
 static Map<String,String> headers(String... values){Map<String,String> m=new HashMap<>();for(int i=0;i<values.length;i+=2)m.put(values[i],values[i+1]);return m;}
 static final String SERVICE="urn:schemas-upnp-org:service:AVTransport:1";
 static Document parse(String s)throws Exception{return DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(new InputSource(new StringReader(s)));}
 static final byte[] DATA="0123456789AB".getBytes(StandardCharsets.US_ASCII);
 DlnaRelay163 relay;
 @After public void close(){if(relay!=null)relay.close();}
 String local(String source,Map<String,String> h)throws Exception{relay=new DlnaRelay163(null);relay.start();return "http://127.0.0.1:"+relay.port()+relay.register(source,"video/mp4",h);}
 HttpURLConnection request(String url,String method,String range)throws Exception{HttpURLConnection c=(HttpURLConnection)new URL(url).openConnection();c.setConnectTimeout(3000);c.setReadTimeout(3000);c.setRequestMethod(method);if(range!=null)c.setRequestProperty("Range",range);return c;}
 byte[] body(HttpURLConnection c)throws Exception{try(InputStream in=c.getResponseCode()>=400?c.getErrorStream():c.getInputStream();ByteArrayOutputStream o=new ByteArrayOutputStream()){if(in!=null){byte[] b=new byte[1024];int n;while((n=in.read(b))!=-1)o.write(b,0,n);}return o.toByteArray();}finally{c.disconnect();}}
 @Test public void fullMovieMimeAndLength()throws Exception{try(Fixture f=new Fixture(e->e.reply(200,headers("Content-Type","video/mp4","Content-Length","12"),DATA))){HttpURLConnection c=request(local(f.url()+"/movie",Collections.emptyMap()),"GET",null);assertEquals(200,c.getResponseCode());assertEquals("video/mp4",c.getContentType());assertEquals(12,c.getContentLength());assertArrayEquals(DATA,body(c));}}
 @Test public void rangeAnd206Preserved()throws Exception{try(Fixture f=new Fixture(e->{assertEquals("bytes=2-5",e.headers.get("range"));e.reply(206,headers("Content-Type","video/mp4","Content-Length","4","Content-Range","bytes 2-5/12"),"2345".getBytes(StandardCharsets.US_ASCII));})){HttpURLConnection c=request(local(f.url()+"/movie",Collections.emptyMap()),"GET","bytes=2-5");assertEquals(206,c.getResponseCode());assertEquals("bytes 2-5/12",c.getHeaderField("Content-Range"));assertArrayEquals("2345".getBytes(StandardCharsets.US_ASCII),body(c));}}
 @Test public void headForwardedWithNoBody()throws Exception{try(Fixture f=new Fixture(e->{assertEquals("HEAD",e.method);e.reply(200,headers("Content-Type","video/x-matroska","Content-Length","12"),DATA);})){HttpURLConnection c=request(local(f.url()+"/movie",Collections.emptyMap()),"HEAD",null);assertEquals("video/x-matroska",c.getContentType());assertEquals(12,c.getContentLength());assertEquals(0,body(c).length);}}
 @Test public void head405FallsBackToProbeWithoutBody()throws Exception{try(Fixture f=new Fixture(e->{if(e.method.equals("HEAD"))e.reply(405,headers("Content-Length","0"),new byte[0]);else {assertEquals("bytes=0-0",e.headers.get("range"));e.reply(206,headers("Content-Type","video/mp4","Content-Length","1","Content-Range","bytes 0-0/12"),new byte[]{48});}})){HttpURLConnection c=request(local(f.url()+"/movie",Collections.emptyMap()),"HEAD",null);assertEquals(200,c.getResponseCode());assertEquals(12,c.getContentLength());assertNull(c.getHeaderField("Content-Range"));assertEquals(0,body(c).length);}}
 @Test public void ignoredRangeDoesNotFake206()throws Exception{try(Fixture f=new Fixture(e->e.reply(200,headers("Content-Type","video/mp4","Content-Length","12"),DATA))){HttpURLConnection c=request(local(f.url()+"/movie",Collections.emptyMap()),"GET","bytes=2-5");assertEquals(200,c.getResponseCode());assertNull(c.getHeaderField("Content-Range"));assertArrayEquals(DATA,body(c));}}
 @Test public void upstream403Preserved()throws Exception{try(Fixture f=new Fixture(e->e.reply(403,headers("Content-Type","text/plain","Content-Length","6"),"denied".getBytes(StandardCharsets.US_ASCII)))){HttpURLConnection c=request(local(f.url()+"/movie",Collections.emptyMap()),"GET",null);assertEquals(403,c.getResponseCode());assertEquals("denied",new String(body(c),StandardCharsets.US_ASCII));}}
 @Test public void mediaHeadersAndRangePassThrough()throws Exception{try(Fixture f=new Fixture(e->{assertEquals("Bearer test",e.headers.get("authorization"));assertEquals("test-cookie",e.headers.get("cookie"));assertEquals("identity",e.headers.get("accept-encoding"));e.reply(200,headers("Content-Length","12"),DATA);})){HttpURLConnection c=request(local(f.url()+"/movie",headers("Authorization","Bearer test","Cookie","test-cookie")),"GET",null);assertArrayEquals(DATA,body(c));}}
 @Test public void redirectDoesNotLeakCredentials()throws Exception{try(Fixture other=new Fixture(e->{assertNull(e.headers.get("authorization"));assertNull(e.headers.get("cookie"));assertNull(e.headers.get("referer"));e.reply(200,headers("Content-Length","12"),DATA);});Fixture first=new Fixture(e->e.reply(302,headers("Location",other.url()+"/movie","Content-Length","0"),new byte[0]))){HttpURLConnection c=request(local(first.url()+"/redirect",headers("Authorization","Bearer secret","Cookie","secret","Referer","http://portal/secret")),"GET",null);assertArrayEquals(DATA,body(c));}}
 @Test public void registeredPathDoesNotExposeSource()throws Exception{String u=local("http://edge/movie?password=secret",Collections.emptyMap());assertFalse(u.contains("secret"));assertFalse(u.contains("edge"));assertTrue(u.contains("/media/"));}
 @Test public void arbitraryUrlsCannotBeRequested()throws Exception{String u=local("http://edge/movie",Collections.emptyMap());HttpURLConnection c=request(u.substring(0,u.indexOf("/media/"))+"/ts?u=http://secret", "GET",null);assertEquals(404,c.getResponseCode());body(c);}
 @Test public void multipleRangesRejectedBeforeUpstream()throws Exception{String u=local("http://unreachable.invalid/movie",Collections.emptyMap());HttpURLConnection c=request(u,"GET","bytes=0-1,5-6");assertEquals(416,c.getResponseCode());body(c);}
 @Test public void mediaEventsContainNoSourceSecrets()throws Exception{List<String> events=Collections.synchronizedList(new ArrayList<>());java.util.concurrent.CountDownLatch bytesStarted=new java.util.concurrent.CountDownLatch(1);relay=new DlnaRelay163(e->{events.add(e);if(e.equals("MEDIA_BYTES_STARTED"))bytesStarted.countDown();});relay.start();try(Fixture f=new Fixture(e->e.reply(200,headers("Content-Length","12"),DATA))){String p=relay.register(f.url()+"/movie?token=SECRET","video/mp4",Collections.emptyMap());HttpURLConnection c=request("http://127.0.0.1:"+relay.port()+p,"GET",null);body(c);assertTrue(bytesStarted.await(2,java.util.concurrent.TimeUnit.SECONDS));assertFalse(events.toString().contains("SECRET"));assertFalse(events.toString().contains("http"));assertEquals(12,relay.bytes(p));}}
 @Test public void sourceFailureReturns502NotSilentSocketClose()throws Exception {int port;try(ServerSocket s=new ServerSocket(0)){port=s.getLocalPort();}HttpURLConnection c=request(local("http://127.0.0.1:"+port+"/movie",Collections.emptyMap()),"GET",null);assertEquals(502,c.getResponseCode());body(c);}
 @Test public void controlThenPlayThenRealMediaBytes()throws Exception {
  AtomicInteger phase=new AtomicInteger();AtomicBoolean fetched=new AtomicBoolean();
  try(Fixture source=new Fixture(e->{assertEquals("bytes=2-5",e.headers.get("range"));e.reply(206,headers("Content-Type","video/mp4","Content-Range","bytes 2-5/12","Content-Length","4"),"2345".getBytes(StandardCharsets.US_ASCII));})){
   String media=local(source.url()+"/movie?token=secret",Collections.emptyMap());
   try(Fixture control=new Fixture(e->{
    assertEquals("POST",e.method);String soap=new String(e.body,StandardCharsets.UTF_8);
    org.w3c.dom.Document d=parse(soap);
    if(e.headers.get("soapaction").contains("SetAVTransportURI")){
     assertEquals(0,phase.getAndIncrement());assertEquals(media,d.getElementsByTagName("CurrentURI").item(0).getTextContent());
     parse(d.getElementsByTagName("CurrentURIMetaData").item(0).getTextContent());
    }else{
     assertTrue(e.headers.get("soapaction").contains("#Play"));assertEquals(1,phase.getAndIncrement());
     HttpURLConnection get=request(media,"GET","bytes=2-5");assertEquals(206,get.getResponseCode());assertEquals("2345",new String(body(get),StandardCharsets.US_ASCII));fetched.set(true);
    }
    e.reply(200,headers("Content-Length","0"),new byte[0]);
   })){
    String svc=SERVICE;
    assertTrue(DlnaControl161.post(control.url()+"/av",svc,"SetAVTransportURI",DlnaSoap163.setUri(svc,media,"فيلم & <عنوان>","video/mp4",true)).success());
    assertTrue(DlnaControl161.post(control.url()+"/av",svc,"Play",DlnaSoap163.simple(svc,"Play",true)).success());assertEquals(2,phase.get());assertTrue(fetched.get());
   }
  }
 }
 @Test public void hlsManifestSegmentsAndKeysRemainSeparate()throws Exception {
  try(Fixture f=new Fixture(e->{
   if(e.path.equals("/live/index.m3u8")){
    byte[] manifest=("#EXTM3U\n#EXT-X-TARGETDURATION:6\n#EXT-X-KEY:METHOD=AES-128,URI=\"key.bin\"\n#EXTINF:6,\nsegment.ts?token=secret\n").getBytes(StandardCharsets.UTF_8);
    e.reply(200,headers("Content-Type","application/vnd.apple.mpegurl","Content-Length",Integer.toString(manifest.length)),manifest);
   }else if(e.path.equals("/live/key.bin"))e.reply(200,headers("Content-Length","3"),new byte[]{1,2,3});
   else {assertEquals("/live/segment.ts?token=secret",e.path);e.reply(200,headers("Content-Type","video/mp2t","Content-Length","12"),DATA);}
  })){
   relay=new DlnaRelay163(null);relay.start();String path=relay.register(f.url()+"/live/index.m3u8","application/vnd.apple.mpegurl",Collections.emptyMap());
   String text=new String(body(request("http://127.0.0.1:"+relay.port()+path,"GET",null)),StandardCharsets.UTF_8);
   assertTrue(text.startsWith("#EXTM3U"));assertFalse(text.contains("token=secret"));assertTrue(text.contains("#EXT-X-KEY:METHOD=AES-128"));assertEquals(0,relay.mediaBytes());
   java.util.regex.Matcher m=java.util.regex.Pattern.compile("URI=\"([^\"]+)\"").matcher(text);assertTrue(m.find());assertArrayEquals(new byte[]{1,2,3},body(request(m.group(1),"GET",null)));
   String segment=null;for(String line:text.split("\n"))if(line.startsWith("http"))segment=line;assertNotNull(segment);assertArrayEquals(DATA,body(request(segment,"GET",null)));
  }
 }
 @Test public void malformedHlsGets502NotFakeTransportStream()throws Exception {
  try(Fixture f=new Fixture(e->e.reply(200,headers("Content-Length","12"),DATA))){relay=new DlnaRelay163(null);relay.start();String path=relay.register(f.url()+"/live.m3u8","application/vnd.apple.mpegurl",Collections.emptyMap());HttpURLConnection c=request("http://127.0.0.1:"+relay.port()+path,"GET",null);assertEquals(502,c.getResponseCode());body(c);}
 }
}
