package com.rabie.tv2;

import com.rabie.tv2.core.settings.updates.UpdateArchive;
import com.rabie.tv2.core.settings.updates.UpdateIdentityPolicy;
import java.io.*;
import java.nio.file.Files;
import java.util.*;
import java.util.zip.GZIPOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import com.rabie.tv2.features.login.*;

public class UpdateSecurityTest {
 private Set<String> signer(String s) { return Collections.singleton(s); }
 @Test public void correctSignedUpgradeAllowed() { assertTrue(UpdateIdentityPolicy.allows("app","app",175,177,signer("a"),signer("a"))); }
 @Test public void wrongPackageDenied() { assertFalse(UpdateIdentityPolicy.allows("app","other",175,177,signer("a"),signer("a"))); }
 @Test public void wrongSignerDenied() { assertFalse(UpdateIdentityPolicy.allows("app","app",175,177,signer("a"),signer("b"))); }
 @Test public void sameVersionDenied() { assertFalse(UpdateIdentityPolicy.allows("app","app",175,175,signer("a"),signer("a"))); }
 @Test public void downgradeDenied() { assertFalse(UpdateIdentityPolicy.allows("app","app",175,174,signer("a"),signer("a"))); }
 @Test public void unsignedDenied() { assertFalse(UpdateIdentityPolicy.allows("app","app",175,177,signer("a"),Collections.emptySet())); }
 @Test public void missingInstalledSignerDenied() { assertFalse(UpdateIdentityPolicy.allows("app","app",175,177,Collections.emptySet(),Collections.emptySet())); }
 @Test public void missingCandidateDenied() { assertFalse(UpdateIdentityPolicy.allows("app",null,175,177,signer("a"),signer("a"))); }
 @Test public void longVersionSupported() { assertTrue(UpdateIdentityPolicy.allows("app","app",2147483648L,2147483649L,signer("a"),signer("a"))); }
 private byte[] gz(byte[] b) throws Exception { ByteArrayOutputStream out=new ByteArrayOutputStream();try(GZIPOutputStream gzip=new GZIPOutputStream(out)){gzip.write(b);}return out.toByteArray(); }
 @Test public void archiveRoundTrip() throws Exception {File dir=Files.createTempDirectory("update-test").toFile();File apk=new File(dir,"app.apk");byte[] data=new byte[8192];new Random(177).nextBytes(data);try{UpdateArchive.unpack(new ByteArrayInputStream(gz(data)),apk,8192);assertArrayEquals(data,Files.readAllBytes(apk.toPath()));}finally{apk.delete();dir.delete();}}
 @Test public void expansionBombRejectedAndOldFilePreserved() throws Exception {File dir=Files.createTempDirectory("update-test").toFile();File apk=new File(dir,"app.apk");Files.write(apk.toPath(),new byte[]{1,2,3});try{try{UpdateArchive.unpack(new ByteArrayInputStream(gz(new byte[20000])),apk,1024);fail();}catch(IOException expected){}assertArrayEquals(new byte[]{1,2,3},Files.readAllBytes(apk.toPath()));assertEquals(1,Objects.requireNonNull(dir.list()).length);}finally{apk.delete();dir.delete();}}
 @Test public void corruptGzipRejected() throws Exception {File dir=Files.createTempDirectory("update-test").toFile();File apk=new File(dir,"app.apk");try{try{UpdateArchive.unpack(new ByteArrayInputStream(new byte[]{1,2,3}),apk);fail();}catch(IOException expected){}assertFalse(apk.exists());assertEquals(0,Objects.requireNonNull(dir.list()).length);}finally{dir.delete();}}
 @Test(expected=IllegalArgumentException.class) public void invalidLimitRejected() throws Exception {UpdateArchive.unpack(new ByteArrayInputStream(new byte[0]),new File("unused"),0);}
}
