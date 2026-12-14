package com.rabie.tv2;

import com.rabie.tv2.castproxy.CastRelay143;
import org.junit.Test;
import java.util.Collections;
import static org.junit.Assert.*;

public class CastMimeConsistency191Test {
 @Test public void bufferedSourcesUseTheRelayMimeIncludingQueriesAndCase() {
  String[][] cases = {{"https://example.test/movie.MP4?token=x", "video/mp4"},
      {"https://example.test/movie.webm?q=x", "video/webm"},
      {"https://example.test/movie.mkv?foo=1", "video/x-matroska"},
      {"https://example.test/movie.ts?foo=1", "video/mp2t"},
      {"https://example.test/movie.m3u8?foo=1", "application/x-mpegURL"},
      {"https://example.test/no-extension", "video/mp4"}};
  for (String[] fixture : cases) {
   assertEquals(fixture[1], CastRelay143.fileMime(fixture[0]));
   assertEquals(fixture[1], new CastRelay143(fixture[0], false, Collections.emptyMap()).contentType());
  }
 }
 @Test public void liveRelayStillAdvertisesHls() {
  assertEquals("application/x-mpegURL", new CastRelay143("https://example.test/live.ts", true, Collections.emptyMap()).contentType());
 }
}
