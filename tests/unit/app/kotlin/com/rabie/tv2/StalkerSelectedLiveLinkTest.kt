package com.rabie.tv2

import com.rabie.tv2.data.sources.stalker.StalkerLiveLinkRepository;
import com.rabie.tv2.domain.sources.TextRequestTransport;
import java.net.URLDecoder;
import java.net.URLEncoder;
import org.junit.Assert.*;
import org.junit.Test;
import com.rabie.tv2.features.login.*

/** Selected-channel request contract, including a portal with only one valid play token.
 * The scripted portal is not evidence of the user's actual provider policy.
 */
class StalkerSelectedLiveLinkTest {
    private class Portal : TextRequestTransport {
        val requests=mutableListOf<String>()
        var issued=0
        var activeLink=""
        override fun get(url:String,onSuccess:(String)->Unit,onError:(String?)->Unit) {
            requests.add(url);issued++;activeLink="http://stream.example/live/selected.ts?token=$issued"
            onSuccess("""{"js":{"cmd":"ffmpeg $activeLink"}}""")
        }
    }
    private fun encode(s:String)=URLEncoder.encode(s,"UTF-8").replace("+","%20")
    @Test fun onlySelectedChannelIsResolvedAndItsTokenRemainsCurrent() {
        val p=Portal();var result=""
        StalkerLiveLinkRepository(p,::encode,{true}).resolve("http://portal","ffmpeg http://localhost/ch/7_",{result=it},{fail()})
        assertEquals(1,p.requests.size);assertEquals(p.activeLink,result)
        assertTrue(p.requests.single().contains("type=itv&action=create_link"))
        assertFalse(p.requests.single().contains("get_all_channels"))
    }
    @Test fun repeatedPlayGetsFreshLinkInsteadOfReusingOldResolvedUrl() {
        val p=Portal();val results=mutableListOf<String>();val repo=StalkerLiveLinkRepository(p,::encode,{true})
        repeat(2){repo.resolve("http://portal","command",{results.add(it)},{fail()})}
        assertEquals(2,p.requests.size);assertNotEquals(results[0],results[1]);assertEquals(p.activeLink,results[1])
    }
    @Test fun cachedChannelCommandIsPreservedIncludingShortLivedFields() {
        val command="ffmpeg http://localhost/ch/7_?play_token=a+b&x=1"
        val p=Portal();StalkerLiveLinkRepository(p,::encode,{true}).resolve("http://portal",command,{},{fail()})
        val raw=p.requests.single().substringAfter("&cmd=").substringBefore("&JsHttpRequest=")
        assertEquals(command,URLDecoder.decode(raw,"UTF-8"))
    }
    @Test fun invalidSelectionDispatchesNothing() {
        val p=Portal();StalkerLiveLinkRepository(p,::encode,{false}).resolve("http://portal","cmd",{fail()},{fail()})
        assertTrue(p.requests.isEmpty())
    }
    @Test fun changedSelectionDiscardsPendingResponse() {
        var callback:((String)->Unit)?=null;var valid=true
        val t=object:TextRequestTransport {override fun get(url:String,onSuccess:(String)->Unit,onError:(String?)->Unit){callback=onSuccess}}
        StalkerLiveLinkRepository(t,::encode,{valid}).resolve("http://portal","cmd",{fail()},{fail()})
        valid=false;callback!!("""{"js":{"url":"http://stream.example/live.ts"}}""")
    }
    @Test fun emptyCommandDoesNotCallPortal() {
        val p=Portal();var failure:StalkerLiveLinkRepository.Failure?=null
        StalkerLiveLinkRepository(p,::encode,{true}).resolve("http://portal"," ",{fail()},{failure=it})
        assertTrue(p.requests.isEmpty());assertEquals(StalkerLiveLinkRepository.Failure.EMPTY_COMMAND,failure)
    }
    @Test fun providerErrorCannotBecomeAPlayableUrl() {
        val t=object:TextRequestTransport {override fun get(url:String,onSuccess:(String)->Unit,onError:(String?)->Unit){onSuccess("""{"js":{"error":"denied"}}""")}}
        var failure:StalkerLiveLinkRepository.Failure?=null
        StalkerLiveLinkRepository(t,::encode,{true}).resolve("http://portal","cmd",{fail()},{failure=it})
        assertEquals(StalkerLiveLinkRepository.Failure.EMPTY_LINK,failure)
    }
    @Test fun transportFailureIsReportedOnceWithoutAutomaticRequestStorm() {
        var requests=0;var failures=0
        val t=object:TextRequestTransport {override fun get(url:String,onSuccess:(String)->Unit,onError:(String?)->Unit){requests++;onError("failed")}}
        StalkerLiveLinkRepository(t,::encode,{true}).resolve("http://portal","cmd",{fail()},{failures++})
        assertEquals(1,requests);assertEquals(1,failures)
    }
}
