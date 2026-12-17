package com.rabie.tv2;
import org.junit.Test;
import static org.junit.Assert.*;
import com.rabie.tv2.features.cast.live.LiveCastSource159;
import com.rabie.tv2.features.main.runtime.*;
public class LiveCastSource159Test {
 @Test public void liveUsesResolvedPortalLink(){assertEquals("https://edge/ch/1?token=abc",LiveCastSource159.select(true,"http://portal/ch/1_","https://edge/ch/1?token=abc"));}
 @Test public void vodUnchanged(){assertEquals("https://vod/movie.mp4",LiveCastSource159.select(false,"https://vod/movie.mp4","https://different/movie.mp4"));}
 @Test public void episodeUnchanged(){assertEquals("https://vod/episode.mkv",LiveCastSource159.select(false,"https://vod/episode.mkv","https://cdn/file.mkv"));}
 @Test public void emptyPreparedFallsBack(){assertEquals("https://a/live.ts",LiveCastSource159.select(true,"https://a/live.ts",""));}
 @Test public void nullPreparedFallsBack(){assertEquals("https://a/live.ts",LiveCastSource159.select(true,"https://a/live.ts",null));}
 @Test public void signedQueryBytesPreserved(){String u="https://edge/live.ts?sig=a%2Fb+X&x=%3D";assertEquals(u,LiveCastSource159.select(true,"http://portal/id",u));}
 @Test public void rescueAlreadySelectedUnchanged(){String u="https://rescue/stream.ts?token=x";assertEquals(u,LiveCastSource159.select(true,u,u));}
 @Test public void unresolvedCommandNotSentAsPrepared(){assertEquals("http://a/live.ts",LiveCastSource159.select(true,"http://a/live.ts","ffmpeg http://portal/id"));}
 @Test public void fileUriNotSent(){assertEquals("http://a/live.ts",LiveCastSource159.select(true,"http://a/live.ts","file:///video.ts"));}
 @Test public void invalidUriFallsBack(){assertEquals("http://a/live.ts",LiveCastSource159.select(true,"http://a/live.ts","https://host/bad link"));}
 @Test public void liveFormatNotRewritten(){String u="http://edge/live/u/p/1.ts";assertEquals(u,LiveCastSource159.select(true,"http://portal/id",u));}
 @Test public void hlsAndDashPreserved(){for(String u:new String[]{"https://edge/live.m3u8","https://edge/live.mpd"})assertEquals(u,LiveCastSource159.select(true,"http://portal/id",u));}
}
