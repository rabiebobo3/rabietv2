package com.rabie.tv2;
import com.rabie.tv2.castproxy.CastRelay143;
import org.junit.Test;
import java.util.Collections;
import static org.junit.Assert.assertEquals;
public class CastMimeConsistency191Test {
 @Test public void bufferedMimeMatchesRelay() {
  String[][] fixtures={{"https://example.test/video.MP4?t=x","video/mp4"},{"https://example.test/video.webm?t=x","video/webm"},{"https://example.test/video.mkv?t=x","video/x-matroska"},{"https://example.test/video.ts?t=x","video/mp2t"},{"https://example.test/video.m3u8?t=x","application/x-mpegURL"},{"https://example.test/opaque","video/mp4"}};
  for(String[] f:fixtures){assertEquals(f[1],CastRelay143.fileMime(f[0]));assertEquals(f[1],new CastRelay143(f[0],false,Collections.emptyMap()).contentType());}
 }
 @Test public void liveRemainsHls(){assertEquals("application/x-mpegURL",new CastRelay143("https://example.test/live.ts",true,Collections.emptyMap()).contentType());}
}
