package com.rabie.tv2.features.dlna.control;
import org.junit.Test;
import static org.junit.Assert.*;
import javax.xml.parsers.*;
import org.w3c.dom.*;
import org.xml.sax.InputSource;
import java.io.*;
import java.net.*;
import com.rabie.tv2.features.dlna.control.DlnaControl161;
import com.rabie.tv2.features.dlna.control.DlnaSoap163;
import com.rabie.tv2.features.sources.m3u.*;
public class DlnaSoap163Test {
 public static final String SERVICE="urn:schemas-upnp-org:service:AVTransport:1";
 public static Document parse(String s)throws Exception{return DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(new InputSource(new StringReader(s)));}
 @Test public void ampersandUrlRoundtrip()throws Exception{String u="http://edge/movie.mp4?a=1&b=a%2Fb+Q";Document d=parse(DlnaSoap163.setUri(SERVICE,u,"فيلم", "video/mp4",true));assertEquals(u,d.getElementsByTagName("CurrentURI").item(0).getTextContent());}
 @Test public void nestedTitleEscapedExactlyOnce()throws Exception{String title="فيلم & <عنوان> \"Q\"";Document d=parse(DlnaSoap163.setUri(SERVICE,"http://edge/a?a=1&b=2",title,"video/mp4",true));Document didl=parse(d.getElementsByTagName("CurrentURIMetaData").item(0).getTextContent());assertEquals(title,didl.getElementsByTagName("dc:title").item(0).getTextContent());assertEquals("http://edge/a?a=1&b=2",didl.getElementsByTagName("res").item(0).getTextContent());}
 @Test public void movieNotFalselyTs()throws Exception{Document d=parse(DlnaSoap163.metadata("http://edge/a","Movie","video/mp4"));assertEquals("http-get:*:video/mp4:*",((Element)d.getElementsByTagName("res").item(0)).getAttribute("protocolInfo"));}
 @Test public void mkvMimePreserved(){assertTrue(DlnaSoap163.metadata("http://edge/a","Movie","video/x-matroska").contains("video/x-matroska"));}
 @Test public void noMetadataFallback()throws Exception{Document d=parse(DlnaSoap163.setUri(SERVICE,"http://edge/a","x","video/mp4",false));assertEquals("",d.getElementsByTagName("CurrentURIMetaData").item(0).getTextContent());}
 @Test public void playHasSpeed()throws Exception{assertEquals("1",parse(DlnaSoap163.simple(SERVICE,"Play",true)).getElementsByTagName("Speed").item(0).getTextContent());}
 @Test public void playWithoutSpeedFallback()throws Exception{assertEquals(0,parse(DlnaSoap163.simple(SERVICE,"Play",false)).getElementsByTagName("Speed").getLength());}
 @Test(expected=IllegalArgumentException.class) public void rejectServiceInjection(){DlnaSoap163.simple("urn:test\r\nx: bad","Play",true);}
 @Test public void socketFailureCategory(){assertEquals("CONNECTION_RESET",DlnaControl161.classify(new SocketException("Connection reset for http://secret/token")));}
 @Test public void protocolFailureCategory(){assertEquals("PROTOCOL_ERROR",DlnaControl161.classify(new ProtocolException("secret")));}
 @Test public void cleartextFailureCategory(){assertEquals("CLEARTEXT_BLOCKED",DlnaControl161.classify(new java.net.UnknownServiceException("CLEARTEXT communication to secret not permitted")));}
 @Test public void stageAndExceptionWithoutMessage(){DlnaControl161.Result r=new DlnaControl161.Result(-1,0,"CONNECTION_RESET","READ_STATUS","SocketException");assertTrue(r.diagnostic().contains("READ_STATUS"));assertFalse(r.diagnostic().contains("http://"));}
}
