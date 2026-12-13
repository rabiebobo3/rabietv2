package com.rabie.tv2;
import com.rabie.tv2.features.catalogue.store.CatalogueSession158;
import org.junit.Test;
import static org.junit.Assert.*;
public class CatalogueSession158Test {
 @Test public void readySessionReusesCatalogue(){assertEquals(CatalogueSession158.Action.REUSE,CatalogueSession158.action(true,true,false));}
 @Test public void missingTokenRenewsSessionOnly(){assertEquals(CatalogueSession158.Action.RENEW_SESSION,CatalogueSession158.action(false,true,false));}
 @Test public void missingBaseRenewsSessionOnly(){assertEquals(CatalogueSession158.Action.RENEW_SESSION,CatalogueSession158.action(true,false,false));}
 @Test public void coldSessionRenewsWithoutFullLoad(){assertEquals(CatalogueSession158.Action.RENEW_SESSION,CatalogueSession158.action(false,false,false));}
 @Test public void handshakeInProgressDoesNotDuplicate(){assertEquals(CatalogueSession158.Action.WAIT,CatalogueSession158.action(false,true,true));}
 @Test public void tokenBeforeProfileStillWaits(){assertEquals(CatalogueSession158.Action.WAIT,CatalogueSession158.action(true,true,true));}
 @Test public void sameRequestMayResume(){assertTrue(CatalogueSession158.valid("A","A",2,2,false,false,1,1));}
 @Test public void serverSwitchCancelsResume(){assertFalse(CatalogueSession158.valid("A","B",2,2,false,false,1,1));}
 @Test public void newRefreshCancelsOldResume(){assertFalse(CatalogueSession158.valid("A","A",2,3,false,false,1,1));}
 @Test public void activeRefreshPreventsCategoryResume(){assertFalse(CatalogueSession158.valid("A","A",2,2,true,false,1,1));}
 @Test public void destroyedScreenCannotResume(){assertFalse(CatalogueSession158.valid("A","A",2,2,false,true,1,1));}
 @Test public void newerCategoryRequestSupersedesOld(){assertFalse(CatalogueSession158.valid("A","A",2,2,false,false,1,2));}
}
