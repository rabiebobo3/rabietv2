package com.rabie.tv2;
import org.junit.Test;
import static org.junit.Assert.*;
import com.rabie.tv2.features.cast.live.LiveCastHandoff160;
import com.rabie.tv2.features.cast.live.LiveCastSource159;
import com.rabie.tv2.features.main.runtime.*;
public class LiveCastHandoff160Test {
 @Test public void resolvedMacLiveCanHandoff(){assertTrue(LiveCastHandoff160.canHandoff(true,true,true,"https://edge/live.ts?token=x"));}
 @Test public void disconnectedCannot(){assertFalse(LiveCastHandoff160.canHandoff(true,true,false,"https://edge/live.ts"));}
 @Test public void notCastingCannot(){assertFalse(LiveCastHandoff160.canHandoff(true,false,true,"https://edge/live.ts"));}
 @Test public void vodCannot(){assertFalse(LiveCastHandoff160.canHandoff(false,true,true,"https://edge/movie.mp4"));}
 @Test public void episodeCannot(){assertFalse(LiveCastHandoff160.canHandoff(false,true,true,"https://edge/episode.mkv"));}
 @Test public void originalCommandCannot(){assertFalse(LiveCastHandoff160.canHandoff(true,true,true,"ffmpeg http://portal/id"));}
 @Test public void emptyCannot(){assertFalse(LiveCastHandoff160.canHandoff(true,true,true,""));}
 @Test public void nullCannot(){assertFalse(LiveCastHandoff160.canHandoff(true,true,true,null));}
 @Test public void fileCannot(){assertFalse(LiveCastHandoff160.canHandoff(true,true,true,"file:///video.ts"));}
 @Test public void hlsCanHandoff(){assertTrue(LiveCastHandoff160.canHandoff(true,true,true,"http://edge/live.m3u8"));}
 @Test public void resolvedBeatsOldPlayerUri(){String u="https://edge/new.ts?x=a%2Fb";assertTrue(LiveCastHandoff160.canHandoff(true,true,true,u));assertEquals(u,LiveCastSource159.select(true,"http://portal/id",u));}
 @Test public void malformedCannot(){assertFalse(LiveCastHandoff160.canHandoff(true,true,true,"https://bad host/live"));}
}
