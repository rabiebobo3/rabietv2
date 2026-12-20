package com.rabie.tv2;
import com.rabie.tv2.core.settings.updates.UpdateInput;
import java.io.*;
import java.nio.charset.StandardCharsets;
import org.junit.Test;
import static org.junit.Assert.*;
public class UpdateInputTest {
 @Test public void validHttps() {assertEquals("https://example.com/update.apk",UpdateInput.requireHttps("https://example.com/update.apk"));}
 @Test(expected=IllegalArgumentException.class) public void denyHttp() {UpdateInput.requireHttps("http://example.com/app.apk");}
 @Test(expected=IllegalArgumentException.class) public void denyFile() {UpdateInput.requireHttps("file:///data/app.apk");}
 @Test(expected=IllegalArgumentException.class) public void denyIntent() {UpdateInput.requireHttps("intent://app");}
 @Test(expected=IllegalArgumentException.class) public void denyCredentialsInUrl() {UpdateInput.requireHttps("https://name:pass@example.com/app.apk");}
 @Test public void boundedUnicode() throws Exception {assertEquals("عربي",UpdateInput.readUtf8(new ByteArrayInputStream("عربي".getBytes(StandardCharsets.UTF_8)),8));}
 @Test(expected=IOException.class) public void oversizedDenied() throws Exception {UpdateInput.readUtf8(new ByteArrayInputStream(new byte[100]),8);}
}
