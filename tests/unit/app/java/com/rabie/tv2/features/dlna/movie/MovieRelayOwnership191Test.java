package com.rabie.tv2.features.dlna.movie;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.*;
import com.rabie.tv2.core.common.memory.*;
import com.rabie.tv2.features.dlna.movie.MovieRelay172;
import com.rabie.tv2.features.dlna.movie.MovieRelay174;
import com.rabie.tv2.features.player.player.*;
import com.rabie.tv2.features.player.engine.*;
import com.rabie.tv2.features.player.recovery.*;
import com.rabie.tv2.playback.session.*;
import com.rabie.tv2.features.player.watchdog.*;
import com.rabie.tv2.features.player.commands.*;

public final class MovieRelayOwnership191Test {
  static final class Upstream implements AutoCloseable {
    final ServerSocket server; final CountDownLatch accepted=new CountDownLatch(1), closed=new CountDownLatch(1);
    final boolean streamForever; volatile Socket peer; final Thread thread;
    Upstream(boolean streamForever) throws Exception {
      this.streamForever=streamForever; server=new ServerSocket(0);
      thread=new Thread(()->{try(Socket s=server.accept()){peer=s; s.setSoTimeout(5000); InputStream in=s.getInputStream(); ByteArrayOutputStream request=new ByteArrayOutputStream(); int state=0,b; while((b=in.read())!=-1){request.write(b); if(request.size()>16384)break; byte[] a=request.toByteArray(); int n=a.length; if(n>=4&&a[n-4]=='\r'&&a[n-3]=='\n'&&a[n-2]=='\r'&&a[n-1]=='\n')break;}
        accepted.countDown(); OutputStream out=s.getOutputStream(); if(streamForever){out.write("HTTP/1.1 200 OK\r\nContent-Type: video/mp4\r\nContent-Length: 1000000\r\nConnection: close\r\n\r\n".getBytes(StandardCharsets.ISO_8859_1));out.flush(); while(in.read()!=-1){} }
        else {out.write("HTTP/1.1 200 OK\r\nContent-Type: video/mp4\r\nContent-Length: 2\r\nConnection: close\r\n\r\nOK".getBytes(StandardCharsets.ISO_8859_1));out.flush();}
      }catch(Exception ignored){}finally{closed.countDown();}} ,"upstream-test"); thread.setDaemon(true); thread.start();
    }
    String url(){return "http://127.0.0.1:"+server.getLocalPort()+"/movie.mp4";}
    public void close(){try{server.close();}catch(Exception ignored){}}
  }
  static void check(boolean ok,String message){if(!ok)throw new AssertionError(message);}
  static Socket request(String relayUrl) throws Exception {
    URL u=new URL(relayUrl); Socket client=new Socket(u.getHost(),u.getPort()); client.setSoTimeout(3000);
    OutputStream out=client.getOutputStream();out.write(("GET "+u.getPath()+" HTTP/1.1\r\nHost: "+u.getHost()+"\r\nConnection: close\r\n\r\n").getBytes(StandardCharsets.ISO_8859_1));out.flush();
    InputStream response=client.getInputStream();int matched=0;while(matched<4){int b=response.read();if(b<0)throw new EOFException("relay closed before response headers");if((matched==0||matched==2)&&b=='\r')matched++;else if((matched==1||matched==3)&&b=='\n')matched++;else matched=(b=='\r'?1:0);}return client;
  }
  static String origin(String url)throws Exception{URL u=new URL(url);return u.getProtocol()+"://"+u.getHost()+":"+u.getPort();}
  @org.junit.Test public void movieRelay172OwnsClientUpstreamAndSoapResourcesAcrossRestart() throws Exception {
    Upstream blocked=new Upstream(true);String relay=MovieRelay172.prepare("127.0.0.1",blocked.url());Socket client=request(relay);check(blocked.accepted.await(2,TimeUnit.SECONDS),"172 upstream did not start");
    MovieRelay172.shutdown();check(blocked.closed.await(3,TimeUnit.SECONDS),"172 upstream read survived shutdown");check(client.getInputStream().read()==-1,"172 client survived shutdown");client.close();blocked.close();
    Upstream quick=new Upstream(false);String restarted=MovieRelay172.prepare("127.0.0.1",quick.url());Socket next=request(restarted);check(next.getInputStream().readAllBytes().length==2,"172 restart body");next.close();MovieRelay172.shutdown();quick.close();
    Upstream soap=new Upstream(true);long command=MovieRelay172.beginCommand();MovieRelay172.prepare("127.0.0.1",quick.url());ExecutorService e=Executors.newSingleThreadExecutor();Future<MovieRelay172.SoapResult> f=e.submit(()->MovieRelay172.post(command,soap.url(),"urn:test","Play","<x/>"));check(soap.accepted.await(2,TimeUnit.SECONDS),"172 SOAP not started");MovieRelay172.beginCommand();check(soap.closed.await(3,TimeUnit.SECONDS),"172 SOAP socket survived command replacement");check(f.get(3,TimeUnit.SECONDS).code==-1,"172 SOAP should cancel on replacement");e.shutdownNow();soap.close();MovieRelay172.shutdown();MovieRelay172.shutdown();
  }
  @org.junit.Test public void movieRelay174OwnsClientUpstreamAndSoapResourcesAcrossReplacement() throws Exception {
    Upstream blocked=new Upstream(true);MovieRelay174.Entry e=new MovieRelay174.Entry(blocked.url(),"video/mp4",-1,true,Collections.emptyMap(),origin(blocked.url()));String relay=MovieRelay174.prepare("127.0.0.1",e);Socket client=request(relay);check(blocked.accepted.await(2,TimeUnit.SECONDS),"174 upstream did not start");
    Upstream replacement=new Upstream(false);MovieRelay174.Entry e2=new MovieRelay174.Entry(replacement.url(),"video/mp4",2,true,Collections.emptyMap(),origin(replacement.url()));String newUrl=MovieRelay174.prepare("127.0.0.1",e2);check(blocked.closed.await(3,TimeUnit.SECONDS),"174 old upstream survived replacement");check(client.getInputStream().read()==-1,"174 old client survived replacement");client.close();Socket next=request(newUrl);check(next.getInputStream().readAllBytes().length==2,"174 replacement body");next.close();MovieRelay174.shutdown();blocked.close();replacement.close();
    Upstream soap=new Upstream(true);Upstream media=new Upstream(false);long command=MovieRelay174.beginCommand();MovieRelay174.prepare("127.0.0.1",new MovieRelay174.Entry(media.url(),"video/mp4",2,true,Collections.emptyMap(),origin(media.url())));ExecutorService ex=Executors.newSingleThreadExecutor();Future<MovieRelay174.SoapResult> f=ex.submit(()->MovieRelay174.post(command,soap.url(),"urn:test","Play","<x/>"));check(soap.accepted.await(2,TimeUnit.SECONDS),"174 SOAP not started");MovieRelay174.beginCommand();check(soap.closed.await(3,TimeUnit.SECONDS),"174 SOAP socket survived command replacement");check(f.get(3,TimeUnit.SECONDS).code==-1,"174 SOAP should cancel on replacement");ex.shutdownNow();soap.close();media.close();MovieRelay174.shutdown();MovieRelay174.shutdown();
  }
  @org.junit.Test public void unsupportedSourceDoesNotDestroyThePreviouslyActiveRelay() throws Exception {
    Upstream upstream=new Upstream(false);
    String relay=MovieRelay172.prepare("127.0.0.1",upstream.url());
    try { MovieRelay172.prepare("127.0.0.1","file:///not-supported"); throw new AssertionError("unsupported scheme accepted"); }
    catch (IOException expected) { }
    Socket client=request(relay);
    check(client.getInputStream().readAllBytes().length==2,"existing relay was damaged by failed replacement");
    client.close();MovieRelay172.shutdown();MovieRelay172.shutdown();upstream.close();
  }


  static final class ProbeConnection extends HttpURLConnection {
    volatile boolean disconnected;
    ProbeConnection() throws Exception { super(new URL("http://fixture/")); }
    public void disconnect(){disconnected=true;}
    public boolean usingProxy(){return false;}
    public void connect(){}
  }

  @org.junit.Test public void probeCleanupRemovesObsoleteTicketsButPreservesReplacementTicket() throws Exception {
    java.lang.reflect.Field generationField=MovieRelay174.class.getDeclaredField("commandGeneration");generationField.setAccessible(true);
    java.lang.reflect.Method track=MovieRelay174.class.getDeclaredMethod("trackProbe",long.class,HttpURLConnection.class);track.setAccessible(true);
    java.lang.reflect.Method cancel=MovieRelay174.class.getDeclaredMethod("cancelProbes");cancel.setAccessible(true);
    java.util.concurrent.atomic.AtomicLong generation=(java.util.concurrent.atomic.AtomicLong)generationField.get(null);
    long oldTicket=generation.get();ProbeConnection oldConnection=new ProbeConnection();
    check((Boolean)track.invoke(null,oldTicket,oldConnection),"old probe registration failed");
    long replacementTicket=generation.incrementAndGet();ProbeConnection replacementConnection=new ProbeConnection();
    check((Boolean)track.invoke(null,replacementTicket,replacementConnection),"replacement probe registration failed");
    cancel.invoke(null);
    check(oldConnection.disconnected,"obsolete probe connection was not disconnected");
    check(!replacementConnection.disconnected,"cleanup for old command disconnected replacement probe");
    generation.incrementAndGet();cancel.invoke(null);
    check(replacementConnection.disconnected,"replacement probe was not disconnected by its own later cancellation");
  }

  @org.junit.Test public void relay174ProbeOwnershipSurvivesSourceRoundTripAToBToA() throws Exception {
    java.lang.reflect.Field generationField=MovieRelay174.class.getDeclaredField("commandGeneration");generationField.setAccessible(true);
    java.lang.reflect.Method track=MovieRelay174.class.getDeclaredMethod("trackProbe",long.class,HttpURLConnection.class);track.setAccessible(true);
    java.lang.reflect.Method untrack=MovieRelay174.class.getDeclaredMethod("untrackProbe",long.class,HttpURLConnection.class);untrack.setAccessible(true);
    java.lang.reflect.Method cancel=MovieRelay174.class.getDeclaredMethod("cancelProbes");cancel.setAccessible(true);
    java.util.concurrent.atomic.AtomicLong generation=(java.util.concurrent.atomic.AtomicLong)generationField.get(null);

    long a1=generation.incrementAndGet(); ProbeConnection firstA=new ProbeConnection();
    check((Boolean)track.invoke(null,a1,firstA),"first A probe registration failed");
    long b=generation.incrementAndGet(); ProbeConnection connectionB=new ProbeConnection();
    check((Boolean)track.invoke(null,b,connectionB),"B probe registration failed");
    long a2=generation.incrementAndGet(); ProbeConnection secondA=new ProbeConnection();
    check((Boolean)track.invoke(null,a2,secondA),"second A probe registration failed");

    // Cleanup of the previous activation must never disconnect the new A activation.
    cancel.invoke(null);
    check(firstA.disconnected,"first A probe was not revoked");
    check(connectionB.disconnected,"B probe was not revoked");
    check(!secondA.disconnected,"old activation cleanup disconnected the new A probe");

    // A late finally block from the first A request cannot unregister the second A request.
    untrack.invoke(null,a1,firstA);
    check(!secondA.disconnected,"late A1 cleanup affected A2");
    generation.incrementAndGet(); cancel.invoke(null);
    check(secondA.disconnected,"A2 probe was not cancelled by its own generation");
  }

  @org.junit.Test public void relay174ProbeIsOwnedAndCancelledDuringBlockedRead() throws Exception {
    Upstream blocked=new Upstream(true);long ticket=MovieRelay174.beginCommand();ExecutorService executor=Executors.newSingleThreadExecutor();
    Future<MovieRelay174.Entry> probe=executor.submit(()->MovieRelay174.probe(ticket,blocked.url(),Collections.emptyMap()));
    check(blocked.accepted.await(2,TimeUnit.SECONDS),"174 probe did not reach upstream");
    MovieRelay174.cancelCommands();check(blocked.closed.await(3,TimeUnit.SECONDS),"174 probe upstream survived command cancellation");
    try { probe.get(3,TimeUnit.SECONDS); throw new AssertionError("cancelled probe returned a result"); }
    catch (ExecutionException expected) { }
    executor.shutdownNow();blocked.close();MovieRelay174.shutdown();
  }

}
