package com.rabie.tv2;

import com.rabie.tv2.castproxy.*;
import org.junit.*;
import static org.junit.Assert.*;

import java.net.*;import java.io.*;import java.util.*;import java.nio.charset.StandardCharsets;
import com.rabie.tv2.core.common.memory.*;
import com.rabie.tv2.features.dlna.live.*;
import com.rabie.tv2.features.login.*;
import com.rabie.tv2.presentation.adapters.*;

public class CastRelay143Test {
 static class Headers extends HashMap<String,String> {
  String getFirst(String name){return get(name.toLowerCase(Locale.US));}
  void set(String name,String value){put(name.toLowerCase(Locale.US),value);}
 }
 interface Handler {void handle(Exchange e)throws IOException;}
 static class Exchange {
  final Socket socket;final Headers request=new Headers(),response=new Headers();final OutputStream out;
  Exchange(Socket s)throws IOException{socket=s;out=s.getOutputStream();}
  Headers getRequestHeaders(){return request;}Headers getResponseHeaders(){return response;}OutputStream getResponseBody(){return out;}
  void sendResponseHeaders(int status,long length)throws IOException{
   StringBuilder h=new StringBuilder("HTTP/1.1 "+status+" Test\r\nConnection: close\r\n");if(length>0)h.append("Content-Length: ").append(length).append("\r\n");
   for(Map.Entry<String,String> e:response.entrySet())h.append(e.getKey()).append(": ").append(e.getValue()).append("\r\n");out.write(h.append("\r\n").toString().getBytes(StandardCharsets.US_ASCII));out.flush();
  }
  void close(){try{socket.close();}catch(Exception ignored){}}
 }
 static class HttpServer {
  ServerSocket socket;Map<String,Handler> handlers=new HashMap<>();
  static HttpServer create(InetSocketAddress addr,int ignored)throws IOException{HttpServer s=new HttpServer();s.socket=new ServerSocket();s.socket.bind(addr);return s;}
  InetSocketAddress getAddress(){return (InetSocketAddress)socket.getLocalSocketAddress();}
  void createContext(String path,Handler handler){handlers.put(path,handler);}
  void start(){Thread t=new Thread(()->{while(!socket.isClosed())try{Socket client=socket.accept();Thread c=new Thread(()->serve(client));c.setDaemon(true);c.start();}catch(IOException e){break;}});t.setDaemon(true);t.start();}
  void serve(Socket client){try{client.setSoTimeout(5000);BufferedReader reader=new BufferedReader(new InputStreamReader(client.getInputStream(),StandardCharsets.US_ASCII));String line=reader.readLine();String path=line.split(" ")[1].split("\\?",2)[0];Exchange ex=new Exchange(client);while((line=reader.readLine())!=null&&!line.isEmpty()){int colon=line.indexOf(':');if(colon>0)ex.request.set(line.substring(0,colon),line.substring(colon+1).trim());}Handler handler=handlers.get(path);if(handler==null){ex.sendResponseHeaders(404,-1);ex.close();}else handler.handle(ex);}catch(Exception ignored){try{client.close();}catch(Exception alsoIgnored){}}}
  void stop(int ignored){try{socket.close();}catch(Exception e){}}
 }
 HttpServer upstream,other;CastRelay143 relay;
 @After public void close(){if(relay!=null)relay.close();if(upstream!=null)upstream.stop(0);if(other!=null)other.stop(0);}
 String server()throws Exception{upstream=HttpServer.create(new InetSocketAddress("127.0.0.1",0),0);return "http://127.0.0.1:"+upstream.getAddress().getPort();}
 byte[] get(String path)throws Exception{HttpURLConnection c=(HttpURLConnection)new URL("http://127.0.0.1:"+relay.port()+path).openConnection();c.setReadTimeout(5000);try{return CastRelay143.readLimited(c.getInputStream(),3*1024*1024);}finally{c.disconnect();}}
 @Test public void hlsRewritesNestedPlaylistsKeysAndSegments()throws Exception{
  String base=server();upstream.createContext("/master",e->{byte[] b=("#EXTM3U\n#EXT-X-STREAM-INF:BANDWIDTH=500000\nsub/list.m3u8?sig=a%2Fb\n").getBytes(StandardCharsets.UTF_8);e.sendResponseHeaders(200,b.length);e.getResponseBody().write(b);e.close();});
  upstream.createContext("/sub/list.m3u8",e->{if(!"Bearer test".equals(e.getRequestHeaders().getFirst("Authorization"))){e.sendResponseHeaders(403,-1);e.close();return;}byte[] b="#EXTM3U\n#EXT-X-KEY:METHOD=AES-128,URI=\"key\"\n#EXTINF:4,\na.ts\n".getBytes(StandardCharsets.UTF_8);e.sendResponseHeaders(200,b.length);e.getResponseBody().write(b);e.close();});
  upstream.createContext("/sub/a.ts",e->{byte[] b=new byte[]{0x47,1,2,3};e.sendResponseHeaders(200,b.length);e.getResponseBody().write(b);e.close();});upstream.start();
  Map<String,String> headers=new HashMap<>();headers.put("Authorization","Bearer test");relay=new CastRelay143(base+"/master?password=secret",true,headers);assertTrue(relay.start());
  String master=new String(get(relay.mediaPath()),StandardCharsets.UTF_8);assertFalse(master.contains("secret"));assertFalse(master.contains(base));String child=master.split("\n")[2];
  String media=new String(get(child),StandardCharsets.UTF_8);assertTrue(media.contains("URI=\"/"));String segment=media.split("\n")[3];assertArrayEquals(new byte[]{0x47,1,2,3},get(segment));
 }
 @Test public void crossOriginRedirectStripsProviderCredentialsAndSensitiveHeaders()throws Exception{
  String base=server();other=HttpServer.create(new InetSocketAddress("127.0.0.1",0),0);String target="http://127.0.0.1:"+other.getAddress().getPort()+"/target";
  final Headers[] received={null};other.createContext("/target",e->{received[0]=e.getRequestHeaders();byte[] body="ok".getBytes(StandardCharsets.US_ASCII);e.sendResponseHeaders(200,body.length);e.getResponseBody().write(body);e.close();});other.start();
  upstream.createContext("/start",e->{e.getResponseHeaders().set("Location",target);e.sendResponseHeaders(302,-1);e.close();});upstream.start();
  Map<String,String> headers=new HashMap<>();headers.put("Authorization","Bearer private");headers.put("Cookie","sid=private");headers.put("Referer",base+"/private");headers.put("X-User-Agent","provider-device");headers.put("User-Agent","relay-test");headers.put("Accept","*/*");
  relay=new CastRelay143(base+"/start",false,headers);assertTrue(relay.start());assertEquals("ok",new String(get(relay.mediaPath()),StandardCharsets.US_ASCII));
  assertNotNull(received[0]);assertNull(received[0].getFirst("Authorization"));assertNull(received[0].getFirst("Cookie"));assertNull(received[0].getFirst("Referer"));assertNull(received[0].getFirst("X-User-Agent"));assertEquals("relay-test",received[0].getFirst("User-Agent"));
 }
 @Test public void sameOriginRedirectRetainsProviderCredentials()throws Exception{
  String base=server();final Headers[] received={null};
  upstream.createContext("/start",e->{e.getResponseHeaders().set("Location",base+"/target");e.sendResponseHeaders(302,-1);e.close();});
  upstream.createContext("/target",e->{received[0]=e.getRequestHeaders();byte[] body="ok".getBytes(StandardCharsets.US_ASCII);e.sendResponseHeaders(200,body.length);e.getResponseBody().write(body);e.close();});upstream.start();
  Map<String,String> headers=new HashMap<>();headers.put("Authorization","Bearer allowed");headers.put("Cookie","sid=allowed");
  relay=new CastRelay143(base+"/start",false,headers);assertTrue(relay.start());assertEquals("ok",new String(get(relay.mediaPath()),StandardCharsets.US_ASCII));
  assertNotNull(received[0]);assertEquals("Bearer allowed",received[0].getFirst("Authorization"));assertEquals("sid=allowed",received[0].getFirst("Cookie"));
 }

 @Test public void fileRangeAndCorsAreForwarded()throws Exception{
  String base=server();upstream.createContext("/movie",e->{String range=e.getRequestHeaders().getFirst("Range");if(!"bytes=2-4".equals(range)){e.sendResponseHeaders(400,-1);e.close();return;}byte[] b="cde".getBytes(StandardCharsets.US_ASCII);e.getResponseHeaders().set("Content-Range","bytes 2-4/6");e.sendResponseHeaders(206,b.length);e.getResponseBody().write(b);e.close();});upstream.start();relay=new CastRelay143(base+"/movie",false,Collections.emptyMap());assertTrue(relay.start());
  HttpURLConnection c=(HttpURLConnection)new URL("http://127.0.0.1:"+relay.port()+relay.mediaPath()).openConnection();c.setRequestProperty("Range","bytes=2-4");try{assertEquals(206,c.getResponseCode());assertEquals("bytes 2-4/6",c.getHeaderField("Content-Range"));assertEquals("*",c.getHeaderField("Access-Control-Allow-Origin"));assertEquals("cde",new String(CastRelay143.readLimited(c.getInputStream(),10),StandardCharsets.US_ASCII));}finally{c.disconnect();}
 }
 @Test public void randomTokenRequiredAndNoOpenProxy()throws Exception{
  relay=new CastRelay143("http://127.0.0.1:9/movie",false,Collections.emptyMap());relay.start();HttpURLConnection c=(HttpURLConnection)new URL("http://127.0.0.1:"+relay.port()+"/file?url=http://example.com").openConnection();try{assertEquals(404,c.getResponseCode());}finally{c.disconnect();}
 }
 @Test public void manifestSizeIsBounded()throws Exception{try{CastRelay143.readLimited(new ByteArrayInputStream(new byte[100]),50);fail();}catch(IOException expected){}}
 static byte[] packet(long ticks){byte[] p=new byte[188];Arrays.fill(p,(byte)0xff);p[0]=0x47;p[1]=0x41;p[2]=0;p[3]=0x30;p[4]=7;p[5]=0x50;p[6]=(byte)(ticks>>25);p[7]=(byte)(ticks>>17);p[8]=(byte)(ticks>>9);p[9]=(byte)(ticks>>1);p[10]=(byte)(((ticks&1)<<7)|0x7e);p[11]=0;p[12]=0;p[13]=0;p[14]=1;p[15]=(byte)0xe0;return p;}
 @Test public void transportWindowIsBoundedAndPacketAligned(){TsWindow143 w=new TsWindow143();for(int i=0;i<100000;i++){byte[] p=packet(i*900L);w.feed(p,0,p.length);}w.finish();assertEquals(100000,w.packets());assertTrue(w.snapshot().size()<=6);assertTrue(w.retainedBytes()<=TsWindow143.MAX_BYTES+TsWindow143.MAX_SEGMENT);for(TsWindow143.Segment s:w.snapshot()){assertEquals(0,s.data.length%188);assertTrue(s.duration>0);}assertTrue(w.playlist().contains("#EXT-X-MEDIA-SEQUENCE:"));System.out.println("CAST143 syntheticTS packets="+w.packets()+" retainedBytes="+w.retainedBytes());}
 @Test public void fragmentedInputAndPcrWrap(){TsWindow143 w=new TsWindow143();for(int i=0;i<2000;i++){byte[] p=packet(((1L<<33)-90000+i*900L)%(1L<<33));w.feed(p,0,17);w.feed(p,17,171);}w.finish();assertEquals(2000,w.packets());for(TsWindow143.Segment s:w.snapshot())assertTrue(s.duration<60);}
 @Test public void stopClosesListener()throws Exception{relay=new CastRelay143("http://127.0.0.1:9/movie",false,Collections.emptyMap());assertTrue(relay.start());java.lang.reflect.Field field=CastRelay143.class.getDeclaredField("server");field.setAccessible(true);ServerSocket listener=(ServerSocket)field.get(relay);assertFalse(listener.isClosed());relay.close();assertTrue(listener.isClosed());}
 @Test public void tsSourceBecomesHls()throws Exception{
  String base=server();upstream.createContext("/live",e->{e.sendResponseHeaders(200,0);try{for(int i=0;i<2000;i++)e.getResponseBody().write(packet(i*900L));}finally{e.close();}});upstream.start();relay=new CastRelay143(base+"/live",true,Collections.emptyMap());assertTrue(relay.start());String manifest=new String(get(relay.mediaPath()),StandardCharsets.UTF_8);assertTrue(manifest.startsWith("#EXTM3U"));String segment=null;for(String line:manifest.split("\n"))if(line.startsWith("segment/")){segment=line;break;}assertNotNull(segment);String prefix=relay.mediaPath().substring(0,relay.mediaPath().lastIndexOf('/')+1);assertEquals(0,get(prefix+segment).length%188);
 }

 @Test public void realH264AacFixtureProducesKeyframeSizedWindows()throws Exception{
  TsWindow143 window=new TsWindow143();try(InputStream input=getClass().getResourceAsStream("/cast143-h264-aac.ts")){assertNotNull(input);byte[] b=new byte[16384];int n;while((n=input.read(b))!=-1)window.feed(b,0,n);}window.finish();assertEquals(6,window.snapshot().size());for(TsWindow143.Segment seg:window.snapshot()){assertTrue(seg.duration>=3.8&&seg.duration<=4.1);assertEquals(0,seg.data.length%188);assertEquals(0x47,seg.data[0]&255);}
 }

 @Test public void startupWaitsForThreeSegments()throws Exception{
  TsWindow143 w=new TsWindow143();for(int i=0;i<500;i++){byte[] p=packet(i*900L);w.feed(p,0,188);}assertEquals(1,w.snapshot().size());
  java.util.concurrent.ExecutorService pool=java.util.concurrent.Executors.newSingleThreadExecutor();
  try{java.util.concurrent.Future<Boolean> ready=pool.submit(()->w.awaitSegments(3,3000));Thread.sleep(100);assertFalse(ready.isDone());for(int i=500;i<2000;i++){byte[] p=packet(i*900L);w.feed(p,0,188);}assertTrue(ready.get(2,java.util.concurrent.TimeUnit.SECONDS));}finally{pool.shutdownNow();w.close();}
 }
 @Test public void reconnectMarksTimelineAndDropsIncompleteTail(){
  TsWindow143 w=new TsWindow143();for(int i=0;i<1000;i++){byte[] p=packet(i*900L);w.feed(p,0,188);}long previous=w.snapshot().get(w.snapshot().size()-1).id;
  w.reconnect();for(int i=0;i<1000;i++){byte[] p=packet(i*900L);w.feed(p,0,188);}w.finish();assertTrue(w.playlist().contains("#EXT-X-DISCONTINUITY\n"));boolean found=false;for(TsWindow143.Segment seg:w.snapshot())if(seg.discontinuity){assertTrue(seg.id>previous);found=true;}assertTrue(found);assertTrue(w.retainedBytes()<=TsWindow143.MAX_BYTES+TsWindow143.MAX_SEGMENT);
 }
 @Test public void reconnectDiscontinuitySequenceSurvivesEviction(){
  TsWindow143 w=new TsWindow143();for(int loop=0;loop<10;loop++){if(loop>0)w.reconnect();for(int i=0;i<1000;i++){byte[] p=packet(i*900L);w.feed(p,0,188);}}w.finish();assertTrue(w.snapshot().size()<=6);assertFalse(w.playlist().contains("#EXT-X-DISCONTINUITY-SEQUENCE:0\n"));
 }
 @Test public void upstreamDisconnectReconnectsBeforeReady()throws Exception{
  String base=server();java.util.concurrent.atomic.AtomicInteger calls=new java.util.concurrent.atomic.AtomicInteger();
  upstream.createContext("/retry",e->{int attempt=calls.incrementAndGet();if(attempt>2){e.sendResponseHeaders(503,-1);e.close();return;}e.sendResponseHeaders(200,0);try{int length=attempt==1?600:2200;for(int i=0;i<length;i++)e.getResponseBody().write(packet(i*900L));}finally{e.close();}});upstream.start();relay=new CastRelay143(base+"/retry",true,Collections.emptyMap());assertTrue(relay.start());assertTrue(calls.get()>=2);assertTrue(relay.reconnects()>=1);assertTrue(relay.bufferedSegments()>=3);String playlist=new String(get(relay.mediaPath()),StandardCharsets.UTF_8);assertTrue(playlist.contains("#EXT-X-DISCONTINUITY\n"));
 }
}
