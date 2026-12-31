package com.rabie.tv2;
import org.junit.Test;
import static org.junit.Assert.*;
import java.net.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import com.rabie.tv2.core.common.memory.*;
import com.rabie.tv2.features.dlna.control.DlnaControl161;
public class DlnaControl161Test {
 @Test public void plainFault(){assertEquals(701,DlnaControl161.faultCode("<errorCode>701</errorCode>"));}
 @Test public void namespacedFault(){assertEquals(714,DlnaControl161.faultCode("<u:errorCode xmlns:u='urn:test'> 714 </u:errorCode>"));}
 @Test public void invalidFault(){assertEquals(0,DlnaControl161.faultCode("<errorCode>secret</errorCode>"));}
 @Test public void successfulReply(){assertTrue(DlnaControl161.response(200,"<ok/>").success());}
 @Test public void soapFaultIn200NotSuccess(){assertFalse(DlnaControl161.response(200,"<s:Fault><errorCode>701</errorCode></s:Fault>").success());}
 @Test public void soapFaultWithoutNumberNotSuccess(){assertEquals("SOAP_FAULT",DlnaControl161.response(200,"<s:Fault/>").error);}
 @Test public void http500NotZero(){assertEquals("HTTP 500",DlnaControl161.response(500,"").diagnostic());}
 @Test public void timeoutLabelNoSecrets(){assertEquals("TIMEOUT",DlnaControl161.classify(new SocketTimeoutException("http://secret/?token=private")));}
 @Test public void connectionLabel(){assertEquals("CONNECT_FAILED",DlnaControl161.classify(new ConnectException("private")));}
 @Test public void invalidControl(){assertEquals("INVALID_CONTROL_URL",DlnaControl161.post("file:///private","urn:test","Play", "<x/>").error);}
 @Test public void noHeaderInjection(){assertEquals("INVALID_SOAP_ACTION",DlnaControl161.post("http://127.0.0.1:1","urn:test\r\nx: secret","Play","<x/>").error);}
 @Test public void realPostAndFaultResponse() throws Exception {
  try(ServerSocket server=new ServerSocket(0,1,InetAddress.getByName("127.0.0.1"))){
   final String[] request={""};
   Thread thread=new Thread(()->{try(Socket sock=server.accept()){
    sock.setSoTimeout(3000);InputStream in=sock.getInputStream();ByteArrayOutputStream header=new ByteArrayOutputStream();int state=0,v;
    while((v=in.read())!=-1){header.write(v);state=(state==0&&v==13)?1:(state==1&&v==10)?2:(state==2&&v==13)?3:(state==3&&v==10)?4:0;if(state==4)break;}
    request[0]=new String(header.toByteArray(),StandardCharsets.UTF_8);
    int length=0;for(String line:request[0].split("\r\n"))if(line.toLowerCase().startsWith("content-length:"))length=Integer.parseInt(line.substring(15).trim());
    for(int i=0;i<length;i++)in.read();
    byte[] body="<s:Fault><u:errorCode>714</u:errorCode></s:Fault>".getBytes(StandardCharsets.UTF_8);
    OutputStream out=sock.getOutputStream();out.write(("HTTP/1.1 500 Error\r\nContent-Length: "+body.length+"\r\nConnection: close\r\n\r\n").getBytes(StandardCharsets.US_ASCII));out.write(body);out.flush();
   }catch(Exception e){throw new RuntimeException(e);}});thread.start();
   DlnaControl161.Result result=DlnaControl161.post("http://127.0.0.1:"+server.getLocalPort()+"/control","urn:test","SetAVTransportURI","<xml>فيلم</xml>");thread.join(4000);
   assertEquals(500,result.http);assertEquals(714,result.fault);assertFalse(result.success());assertTrue(request[0].contains("POST /control HTTP/1.1"));assertTrue(request[0].contains("\"urn:test#SetAVTransportURI\""));
  }
 }
}
