package com.rabie.tv2;
import org.junit.Test;
import static org.junit.Assert.*;
import com.rabie.tv2.core.common.memory.*;
import com.rabie.tv2.features.dlna.control.DlnaControl161;
import com.rabie.tv2.features.dlna.control.DlnaEndpoint162;
import com.rabie.tv2.features.sources.m3u.*;
public class DlnaEndpoint162Test {
 private String xml(String base,String control){return "<root xmlns='urn:schemas-upnp-org:device-1-0'>"+base+"<device><friendlyName>TV &amp; Box</friendlyName><serviceList><service><serviceType>urn:schemas-upnp-org:service:AVTransport:1</serviceType><controlURL>"+control+"</controlURL></service></serviceList></device></root>";}
 @Test public void absoluteNotPrepended(){assertEquals("http://tv:123/av/control",DlnaEndpoint162.resolve("http://tv:80/desc.xml","","http://tv:123/av/control"));}
 @Test public void rootRelative(){assertEquals("http://tv:80/control",DlnaEndpoint162.resolve("http://tv:80/dir/desc.xml","","/control"));}
 @Test public void descriptionRelative(){assertEquals("http://tv/dir/av/control",DlnaEndpoint162.resolve("http://tv/dir/desc.xml","","av/control"));}
 @Test public void urlBaseRespected(){assertEquals("http://tv:1400/service/control",DlnaEndpoint162.resolve("http://tv/desc.xml","http://tv:1400/service/","control"));}
 @Test public void xmlEntitiesDecoded(){DlnaEndpoint162.Endpoint e=DlnaEndpoint162.parse(xml("","/control?a=1&amp;b=2"),"http://tv/desc.xml");assertNotNull(e);assertEquals("TV & Box",e.name);assertEquals("http://tv/control?a=1&b=2",e.control);}
 @Test public void serviceOrderNotAssumed(){String s=xml("","/av").replace("<controlURL>/av</controlURL>","").replace("<serviceType>","<controlURL>/av</controlURL><serviceType>");assertEquals("http://tv/av",DlnaEndpoint162.parse(s,"http://tv/desc.xml").control);}
 @Test public void otherServiceNotSelected(){String s=xml("","/av").replace("<serviceList>","<serviceList><service><serviceType>urn:schemas-upnp-org:service:ConnectionManager:1</serviceType><controlURL>/wrong</controlURL></service>");assertEquals("http://tv/av",DlnaEndpoint162.parse(s,"http://tv/desc.xml").control);}
 @Test public void prefixedXml(){String s=xml("", "/av").replace("xmlns=", "xmlns:u=").replaceAll("<(?!/)(root|device|friendlyName|serviceList|service|serviceType|controlURL)([ >])", "<u:$1$2").replaceAll("</(root|device|friendlyName|serviceList|service|serviceType|controlURL)>","</u:$1>");assertNotNull(DlnaEndpoint162.parse(s,"http://tv/desc.xml"));}
 @Test public void rejectExternalEntities(){assertNull(DlnaEndpoint162.parse("<!DOCTYPE root [<!ENTITY x SYSTEM 'file:///secret'>]>"+xml("","/av"),"http://tv/desc.xml"));}
 @Test public void rejectNonHttp(){assertEquals("",DlnaEndpoint162.resolve("http://tv/desc.xml","","file:///control"));}
 @Test public void rejectMissingService(){assertNull(DlnaEndpoint162.parse(xml("","/av").replace("AVTransport","ConnectionManager"),"http://tv/desc.xml"));}
 @Test public void rejectEmptyControl(){assertNull(DlnaEndpoint162.parse(xml("",""),"http://tv/desc.xml"));}
 @Test public void legacyAbsoluteControlFailsWhileResolvedControlSucceeds() throws Exception {
  try(java.net.ServerSocket server=new java.net.ServerSocket(0,2,java.net.InetAddress.getByName("127.0.0.1"))){
   server.setSoTimeout(7000);
   Thread fixture=new Thread(()->{try { for(int attempt=0;attempt<2;attempt++)try(java.net.Socket sock=server.accept()){
    sock.setSoTimeout(3000);java.io.InputStream in=sock.getInputStream();java.io.ByteArrayOutputStream bytes=new java.io.ByteArrayOutputStream();int state=0,v;
    while((v=in.read())!=-1){bytes.write(v);state=(state==0&&v==13)?1:(state==1&&v==10)?2:(state==2&&v==13)?3:(state==3&&v==10)?4:0;if(state==4)break;}
    String header=new String(bytes.toByteArray(),java.nio.charset.StandardCharsets.UTF_8);int length=0;
    for(String line:header.split("\r\n"))if(line.toLowerCase().startsWith("content-length:"))length=Integer.parseInt(line.substring(15).trim());for(int n=0;n<length;n++)in.read();
    int status=header.startsWith("POST /av/control HTTP/1.1")?200:404;
    java.io.OutputStream out=sock.getOutputStream();out.write(("HTTP/1.1 "+status+" Result\r\nContent-Length: 0\r\nConnection: close\r\n\r\n").getBytes(java.nio.charset.StandardCharsets.US_ASCII));out.flush();
   }}catch(Exception e){throw new RuntimeException(e);}});fixture.start();
   String origin="http://127.0.0.1:"+server.getLocalPort(),control=origin+"/av/control";
   String legacy=origin+"/"+control;
   String resolved=DlnaEndpoint162.parse(xml("",control),origin+"/desc.xml").control;
   assertEquals(404,DlnaControl161.post(legacy,"urn:test","SetAVTransportURI","<x/>").http);
   assertTrue(DlnaControl161.post(resolved,"urn:test","SetAVTransportURI","<x/>").success());fixture.join(4000);assertFalse(fixture.isAlive());
  }
 }
}
