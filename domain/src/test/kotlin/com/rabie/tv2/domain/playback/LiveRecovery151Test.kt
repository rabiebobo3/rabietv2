package com.rabie.tv2.domain.playback

import org.junit.Assert.*;
import org.junit.Test;

class LiveRecovery151Test {
 @Test fun exactDeadline(){val g=LiveRecovery151();g.fail("a",100);assertFalse(g.due(6099));assertTrue(g.due(6100))}
 @Test fun retriesDoNotResetDeadline(){val g=LiveRecovery151();g.fail("a",100);g.fail("a",3000);g.fail("a",6000);assertEquals(100,g.since);assertTrue(g.due(6100))}
 @Test fun healthyFramesCancel(){val g=LiveRecovery151();g.fail("a",100);g.recovered();assertFalse(g.due(10000))}
 @Test fun channelChangeCancels(){val g=LiveRecovery151();g.fail("a",100);g.select("b");assertFalse(g.due(10000));g.fail("b",10000);assertFalse(g.due(15000))}
 @Test fun dispatchOnce(){val g=LiveRecovery151();g.fail("a",0);assertTrue(g.due(6000));g.dispatch();assertFalse(g.due(9000))}
 @Test fun pauseReset(){val g=LiveRecovery151();g.fail("a",0);g.reset();assertFalse(g.waiting());assertFalse(g.due(6000))}
 @Test fun freezeUsesLastProgress(){val g=LiveRecovery151();g.fail("a",2200,1000);assertTrue(g.due(7000))}
 @Test fun futureTimestampClamped(){val g=LiveRecovery151();g.fail("a",1000,2000);assertEquals(1000,g.since)}
 @Test fun newStallAfterRecovery(){val g=LiveRecovery151();g.fail("a",0);g.dispatch();g.recovered();g.fail("a",10000);assertFalse(g.due(15999));assertTrue(g.due(16000))}
}
