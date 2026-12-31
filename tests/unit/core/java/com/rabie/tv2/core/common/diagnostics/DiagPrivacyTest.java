package com.rabie.tv2.core.common.diagnostics;
import org.junit.Test;
import static org.junit.Assert.*;
public class DiagPrivacyTest {
 @Test public void redactsStructuredSecretsBeforeTruncation() {
  String[] messages={"http://server/live/syntheticUser/syntheticPass/1.ts", "password=syntheticPass", "\"token\":\"syntheticPass\"", "Authorization: Bearer syntheticPass", "Cookie=syntheticPass", "mac=00:11:22:33:44:55", "rtsp://syntheticUser:syntheticPass@host/path"};
  for(String message:messages){String safe=Diag.redactMessage(message);assertFalse(safe,safe.contains("syntheticPass"));assertFalse(safe,safe.contains("syntheticUser"));assertFalse(safe,safe.contains("00:11:22:33:44:55"));}
 }
 @Test public void ordinaryMessagesAndNullRemainUseful(){assertNull(Diag.redactMessage(null));assertEquals("connection timed out",Diag.redactMessage("connection timed out"));}
 @Test public void summaryKeepsLocationTypeCountWithoutUrlCredentials(){Diag.reset();Diag.swallowed(new IllegalStateException("http://host/live/syntheticUser/syntheticPass/1"));String s=Diag.snapshot();assertTrue(s,s.contains("IllegalStateException"));assertTrue(s,s.contains("DiagPrivacyTest.java"));assertFalse(s,s.contains("syntheticPass"));assertFalse(s,s.contains("syntheticUser"));}
 @Test public void concurrentSnapshotsRemainAvailable() throws Exception {
  Diag.reset();Thread writer=new Thread(()->{for(int i=0;i<1000;i++)Diag.swallowed(new IllegalStateException("password=syntheticPass"));});writer.start();
  for(int i=0;i<100;i++){String s=Diag.snapshot();assertFalse(s,s.contains("syntheticPass"));assertFalse(s,s.contains("تعذر إنشاء"));}writer.join();assertTrue(Diag.snapshot().contains("IllegalStateException"));
 }
}
