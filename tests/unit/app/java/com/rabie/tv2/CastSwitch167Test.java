package com.rabie.tv2;
import org.junit.Test;
import static org.junit.Assert.*;
import com.rabie.tv2.features.cast.live.CastSwitch167;
import com.rabie.tv2.features.main.runtime.*;

public class CastSwitch167Test {
 private CastSwitch167 gate(){return new CastSwitch167(7,"http://phone/new",1000);}
 @Test public void oldChannelPlayingDoesNotConfirmNew(){assertEquals(CastSwitch167.Outcome.WAITING,gate().observe(7,"http://phone/old",true,false,2000));}
 @Test public void newChannelPlayingIsObserved(){assertEquals(CastSwitch167.Outcome.PLAYING,gate().observe(7,"http://phone/new",true,false,2000));}
 @Test public void oldGenerationCannotOverrideNewRequest(){assertEquals(CastSwitch167.Outcome.STALE,gate().observe(8,"http://phone/new",true,false,2000));}
 @Test public void missingIdentityCannotConfirm(){assertEquals(CastSwitch167.Outcome.WAITING,gate().observe(7,null,true,false,2000));}
 @Test public void bufferedNewContentIsNotPlayingYet(){assertEquals(CastSwitch167.Outcome.WAITING,gate().observe(7,"http://phone/new",false,false,3000));}
 @Test public void pauseIsNotFailureAndMustNotBeOverridden(){assertEquals(CastSwitch167.Outcome.PAUSED,gate().observe(7,"http://phone/new",false,true,22000));}
 @Test public void unchangedOldChannelEventuallyTimesOut(){assertEquals(CastSwitch167.Outcome.TIMED_OUT,gate().observe(7,"http://phone/old",true,false,21000));}
 @Test public void delayedNewChannelCanStillConfirm(){assertEquals(CastSwitch167.Outcome.PLAYING,gate().observe(7,"http://phone/new",true,false,21000));}
 @Test public void staleTimeoutCannotFailCurrentChannel(){assertEquals(CastSwitch167.Outcome.STALE,gate().observe(8,"http://phone/old",false,false,21000));}
 @Test(expected=IllegalArgumentException.class) public void emptyIdentityRejected(){new CastSwitch167(1,"",0);}
}
