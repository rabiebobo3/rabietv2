package com.rabie.tv2;
import com.rabie.tv2.core.navigation.BackRoute154;
import org.junit.Test;
import static org.junit.Assert.*;
public class BackRoute154Test {
 @Test public void rootRequiresConfirmation(){assertEquals(BackRoute154.Action.CONFIRM_NAVIGATION,BackRoute154.choose(false,false,false,false));}
 @Test public void sidePanelClosesBeforeAnythingElse(){assertEquals(BackRoute154.Action.HIDE_SIDE_PANEL,BackRoute154.choose(true,true,true,true));}
 @Test public void controlsHideBeforeLeavingVideo(){assertEquals(BackRoute154.Action.HIDE_CONTROLS,BackRoute154.choose(false,true,true,true));}
 @Test public void fullscreenBackNeverReturnsHome(){assertEquals(BackRoute154.Action.LEAVE_FULLSCREEN,BackRoute154.choose(false,true,false,false));}
 @Test public void folderBackStaysInCatalogue(){assertEquals(BackRoute154.Action.PARENT_FOLDER,BackRoute154.choose(false,false,false,true));}
 @Test public void staleOverlayFlagOutsideFullscreenCannotConsumeBack(){assertEquals(BackRoute154.Action.CONFIRM_NAVIGATION,BackRoute154.choose(false,false,true,false));}
 @Test public void everyStateIsAnInternalOrConfirmedRoute(){for(int i=0;i<16;i++)assertNotNull(BackRoute154.choose((i&1)!=0,(i&2)!=0,(i&4)!=0,(i&8)!=0));}
}
