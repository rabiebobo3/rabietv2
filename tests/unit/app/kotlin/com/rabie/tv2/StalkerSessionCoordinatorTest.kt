package com.rabie.tv2

import com.rabie.tv2.data.sources.stalker.StalkerTokenDecoder;
import com.rabie.tv2.domain.sources.StalkerSessionCoordinator;
import com.rabie.tv2.domain.sources.StalkerSessionPort;
import org.junit.Assert.*;
import org.junit.Test;
import com.rabie.tv2.core.common.memory.*
import com.rabie.tv2.features.login.*
import com.rabie.tv2.features.main.runtime.*
import com.rabie.tv2.features.sources.stalker.*
import com.rabie.tv2.core.storage.*
import com.rabie.tv2.domain.account.*
import com.rabie.tv2.domain.sources.*
import com.rabie.tv2.domain.sources.StalkerApiUrl
import com.rabie.tv2.domain.sources.StalkerPortalEndpoint
import com.rabie.tv2.domain.sources.StalkerReconnectTopUp
import com.rabie.tv2.domain.sources.StalkerSessionState191
import com.rabie.tv2.domain.sources.TextRequestTransport
import com.rabie.tv2.features.main.navigation.*
import com.rabie.tv2.features.main.ui.MainUi.*
import com.rabie.tv2.features.player.player.*
import com.rabie.tv2.features.sources.m3u.*
import com.rabie.tv2.features.sources.servers.MainFailover.*
import com.rabie.tv2.features.player.engine.*
import com.rabie.tv2.features.player.recovery.*
import com.rabie.tv2.playback.session.*
import com.rabie.tv2.features.player.watchdog.*
import com.rabie.tv2.features.player.commands.*
class StalkerSessionCoordinatorTest {

    @Test fun actualSessionDeclarationsKeep191DefaultsAndBothAccessorDirections() {
        val old=FrozenSessionFields191();val now=GroupedSessionFields191()
        assertEquals(old.snapshot(),now.snapshot())
        assertEquals(listOf("","",emptyMap<String,String>(),"","",false),now.snapshot())
        old.stalkerToken="fixture-token";old.stalkerCookie="fixture-cookie";old.stalkerHeaders["Custom"]="keep"
        old.stalkerBasePath="http://fixture/";old.stalkerMac="00:11:22:33:44:55";old.stalkerReconnectOnly=true
        now.stalkerToken="fixture-token";now.stalkerCookie="fixture-cookie";now.stalkerHeaders["Custom"]="keep"
        now.stalkerBasePath="http://fixture/";now.stalkerMac="00:11:22:33:44:55";now.stalkerReconnectOnly=true
        assertEquals(old.snapshot(),now.snapshot())
        val state=now.stalkerSessionState
        assertEquals(now.snapshot(),listOf(state.token,state.cookie,state.headers.toMap(),state.basePath,state.mac,state.reconnectOnly))
        state.token="renewed";state.cookie="changed";state.headers.clear();state.basePath="other";state.mac="next";state.reconnectOnly=false
        old.stalkerToken="renewed";old.stalkerCookie="changed";old.stalkerHeaders.clear()
        old.stalkerBasePath="other";old.stalkerMac="next";old.stalkerReconnectOnly=false
        assertEquals(old.snapshot(),now.snapshot())
    }
    @Test fun sessionHeaderIdentityReassignmentAndLazyRequestReadsStay191Compatible() {
        val old=FrozenSessionFields191();val now=GroupedSessionFields191()
        val headers=now.stalkerHeaders
        assertSame(headers,now.stalkerSessionState.headers)
        val beforeHeaders={HashMap(old.stalkerHeaders).apply {put("Cookie",old.stalkerCookie)}}
        val currentHeaders={HashMap(now.stalkerHeaders).apply {put("Cookie",now.stalkerCookie)}}
        old.stalkerHeaders["Authorization"]="Bearer first";now.stalkerHeaders["Authorization"]="Bearer first"
        old.stalkerCookie="first";now.stalkerCookie="first"
        val first=currentHeaders();assertEquals(beforeHeaders(),first)
        old.stalkerHeaders.clear();now.stalkerHeaders.clear()
        assertSame(headers,now.stalkerHeaders)
        val replacement=linkedMapOf("Authorization" to "Bearer second")
        old.stalkerHeaders=LinkedHashMap(replacement);now.stalkerHeaders=replacement
        old.stalkerCookie="second";now.stalkerCookie="second"
        assertSame(replacement,now.stalkerHeaders);assertSame(replacement,now.stalkerSessionState.headers)
        assertEquals(beforeHeaders(),currentHeaders())
        assertEquals("Bearer first",first["Authorization"]);assertEquals("first",first["Cookie"])
        assertNotSame(first,now.stalkerHeaders)
    }
    @Test fun sessionHolderSurvivesResetsAndPendingReadersWithoutCrossScreenSharing() {
        val old=FrozenSessionFields191();val now=GroupedSessionFields191();val state=now.stalkerSessionState
        val beforeCallback={old.snapshot()};val callback={now.snapshot()}
        old.stalkerToken="pending";now.stalkerToken="pending"
        old.stalkerHeaders["X"]="pending";now.stalkerHeaders["X"]="pending"
        old.stalkerToken="";old.stalkerCookie="";old.stalkerHeaders.clear();old.stalkerReconnectOnly=false
        now.stalkerToken="";now.stalkerCookie="";now.stalkerHeaders.clear();now.stalkerReconnectOnly=false
        assertEquals(beforeCallback(),callback());assertSame(state,now.stalkerSessionState)
        val other=GroupedSessionFields191()
        assertNotSame(state,other.stalkerSessionState);assertNotSame(now.stalkerHeaders,other.stalkerHeaders)
        now.stalkerHeaders["X"]="only-current"
        assertTrue(other.stalkerHeaders.isEmpty())
        assertEquals(listOf("","",emptyMap<String,String>(),"","",false),other.snapshot())
    }

    @Test fun acceptedTokenTransitionPreservesOriginalWritesAndHeaderIdentity() {
        for(value in listOf("", "token", "  whitespace  ")) {
            val before=FrozenSessionFields191();val now=GroupedSessionFields191()
            val headers=now.stalkerHeaders
            before.stalkerToken=value;before.stalkerHeaders.put("Authorization","Bearer "+value)
            now.stalkerSessionState.acceptToken191(value)
            assertEquals(before.snapshot(),now.snapshot());assertSame(headers,now.stalkerHeaders)
        }
    }
    @Test fun credentialClearRetains191PartialWritesAndOtherSessionFields() {
        for(throwClear in listOf(false,true)) {
            fun headers()=object:java.util.LinkedHashMap<String,String>() {
                override fun clear() {if(throwClear)throw IllegalStateException("clear");super.clear()}
            }.apply {put("Authorization","Bearer old")}
            val before=FrozenSessionFields191().apply {
                stalkerToken="old";stalkerCookie="cookie";stalkerBasePath="base";stalkerMac="mac";stalkerReconnectOnly=true;stalkerHeaders=headers()
            }
            val now=GroupedSessionFields191().apply {
                stalkerToken="old";stalkerCookie="cookie";stalkerBasePath="base";stalkerMac="mac";stalkerReconnectOnly=true;stalkerHeaders=headers()
            }
            val reference=now.stalkerHeaders
            val a=runCatching {before.stalkerToken="";before.stalkerCookie="";before.stalkerHeaders.clear()}
            val b=runCatching {now.stalkerSessionState.clearCredentials191()}
            assertEquals(a.exceptionOrNull()?.javaClass,b.exceptionOrNull()?.javaClass)
            assertEquals(before.snapshot(),now.snapshot());assertSame(reference,now.stalkerHeaders)
            assertEquals("base",now.stalkerBasePath);assertEquals("mac",now.stalkerMac);assertTrue(now.stalkerReconnectOnly)
        }
    }
    @Test fun actual191HandshakeListenerKeepsTokenAcceptanceProfileAndRetryBoundaries() {
        val replies=listOf("bad","{}","{\"js\":null}","{\"js\":5}","{\"js\":\"direct\"}",
            "{\"js\":{\"token\":\"accepted\"}}","{\"js\":{\"random\":\"random-value\"}}",
            "{\"js\":{\"token\":\"\",\"random\":\"not-fallback\"}}",
            "{\"js\":{\"token\":\"   \"}}","{\"js\":{\"token\":null}}",
            "{\"js\":{\"token\":123}}","{\"js\":{\"token\":{\"nested\":true}}}")
        for(reply in replies) for(failure in 0..3) {
            fun screen()=GroupedSessionFields191().apply {
                failureMode=failure;stalkerToken="prior"
                stalkerHeaders=object:java.util.LinkedHashMap<String,String>() {
                    override fun put(key:String,value:String):String? {
                        if(failure==1 && key=="Authorization")throw IllegalStateException("header")
                        return super.put(key,value)
                    }
                }.apply {put("Existing","keep")}
            }
            val before=screen();val now=screen()
            val a=runCatching {before.frozenHandshakeReply191(reply,"base","mac",2)}
            val b=runCatching {now.actualHandshakeReply191(reply,"base","mac",2)}
            assertEquals(a.exceptionOrNull()?.javaClass,b.exceptionOrNull()?.javaClass)
            assertEquals(before.snapshot(),now.snapshot());assertEquals(before.events,now.events)
            assertEquals(before.delayed.size,now.delayed.size)
            for(i in before.delayed.indices) {before.delayed[i]();now.delayed[i]();assertEquals(before.events,now.events)}
        }
    }

    @Test fun existingTokenDecoderMatchesExact191TypesPrecedenceAndExceptions() {
        val values=listOf("null","false","0","123","{}","[]","\"\"","\"  \"","\"token-value\"")
        val responses=mutableListOf("bad","[]","null","{}")
        for(value in values) {
            responses.add("{\"js\":"+value+"}")
            responses.add("{\"js\":{\"token\":"+value+",\"random\":\"not-fallback\"}}")
            responses.add("{\"js\":{\"random\":"+value+"}}")
        }
        for(response in responses) {
            val before=runCatching {frozenHandshakeToken191(response)}
            val after=runCatching {StalkerTokenDecoder.read(response)}
            assertEquals(before.getOrNull(),after.getOrNull())
            assertEquals(before.exceptionOrNull()?.javaClass,after.exceptionOrNull()?.javaClass)
        }
    }

    @Test fun sessionRequestAdaptersKeep191UrlsTimeoutsHeadersAndCallbackOrder() {
        for(plan in 0..4) for(reconnect in listOf(false,true)) for(queued in listOf(false,true))
            for(base in listOf("http://fixture","http://fixture/","http://fixture/portal.php")) for(start in listOf(0,5,6)) {
                val old=SessionWireScreen191(queued).apply {stalkerReconnectOnly=reconnect}
                val now=SessionWireScreen191(queued).apply {stalkerReconnectOnly=reconnect}
                fun compare(a:()->Unit,b:()->Unit) {
                    val x=runCatching(a);val y=runCatching(b)
                    assertEquals(x.exceptionOrNull()?.javaClass,y.exceptionOrNull()?.javaClass)
                    assertEquals(old.snapshot(),now.snapshot())
                }
                compare({old.frozenPerformHandshake191(base,"mac",start)},{now.performHandshake(base,"mac",start)})
                var index=0;var steps=0
                while(index<old.requestQueue.size||old.scheduled.isNotEmpty()||old.ui.isNotEmpty()) {
                    assertTrue(++steps<30)
                    if(index<old.requestQueue.size) {
                        old.stalkerCookie="cookie:$steps";now.stalkerCookie="cookie:$steps"
                        old.stalkerHeaders["X-Current"]="$steps";now.stalkerHeaders["X-Current"]="$steps"
                        old.REQUEST_TAG="tag:$steps";now.REQUEST_TAG="tag:$steps"
                        val before=old.requestQueue[index];val after=now.requestQueue[index];index++
                        assertEquals(before.snapshot(),after.snapshot())
                        val handshake=before.url.contains("action=handshake")
                        assertEquals(if(handshake)5000 else 300000,after.timeout)
                        val error=(plan==1&&handshake)||(plan==3&&before.url.contains("action=get_profile"))||
                            (plan==4&&before.url.contains("action=get_settings"))
                        val response=if(plan==2&&handshake) "{}" else "{\"js\":{\"token\":\"accepted\"}}"
                        if(error)compare({before.error("network")},{after.error("network")})
                        else compare({before.success(response)},{after.success(response)})
                    } else if(old.scheduled.isNotEmpty()) {
                        compare({old.scheduled.removeAt(0)()},{now.scheduled.removeAt(0)()})
                    } else compare({old.ui.removeAt(0).run()},{now.ui.removeAt(0).run()})
                }
                assertEquals(old.snapshot(),now.snapshot())
            }
    }
    @Test fun sharedSessionTransportFactoryKeepsDefaultTimeoutAndLazyHeaderCopy() {
        val screen=SessionWireScreen191(false)
        screen.stalkerCookie="old";screen.stalkerHeaders["Custom"]="keep"
        screen.legacyStalkerText191().get("exact-url",{},{})
        val request=screen.requestQueue.single()
        screen.stalkerCookie="new";screen.stalkerHeaders["Authorization"]="Bearer renewed";screen.REQUEST_TAG="changed"
        assertEquals("initial-tag",request.tag);assertEquals(300000,request.timeout);assertEquals("exact-url",request.url)
        val headers=request.headers()
        assertEquals("new",headers["Cookie"]);assertEquals("Bearer renewed",headers["Authorization"])
        assertNotSame(screen.stalkerHeaders,headers);assertFalse(screen.stalkerHeaders.containsKey("Cookie"))
    }

    @Test fun handshake191CoordinatorKeepsPreRequestFailuresOutsideResponseCatch() {
        var requests=0;var retries=0;var failures=0
        fun run(attempt:Int,max:Int,throwRequest:Boolean=false)=runCatching {
            com.rabie.tv2.domain.sources.StalkerSessionState191().apply {maxRetries=max}.handshake191("base",attempt,
                {_,_,_->requests++;if(throwRequest)throw IllegalStateException("request")},
                {"token"},{_,_,_->},{},{},{_,_->retries++},{failures++;throw IllegalStateException("failed")})
        }
        val exhausted=run(6,6)
        assertTrue(exhausted.exceptionOrNull() is IllegalStateException)
        assertEquals(1,failures);assertEquals(0,requests);assertEquals(0,retries)
        val negative=run(-1,6)
        assertTrue(negative.exceptionOrNull() is IndexOutOfBoundsException)
        assertEquals(0,requests);assertEquals(0,retries)
        val requestFailure=run(0,6,true)
        assertTrue(requestFailure.exceptionOrNull() is IllegalStateException)
        assertEquals(1,requests);assertEquals(0,retries)
    }
    @Test fun profile191PreservesRawIndexAndSynchronousFailureBoundaries() {
        var requests=0;var settings=0
        fun run(attempt:Int, fail:Boolean=false)=runCatching {
            com.rabie.tv2.domain.sources.StalkerSessionState191().profile191("raw/",attempt,
                {_,_,_-> requests++;if(fail)throw IllegalStateException("request")},
                {settings++})
        }
        assertTrue(run(-1).exceptionOrNull() is IndexOutOfBoundsException)
        assertEquals(0,requests)
        assertTrue(run(0,true).exceptionOrNull() is IllegalStateException)
        assertEquals(1,requests);assertEquals(0,settings)
    }
    @Test fun settings191ReadsCurrentReconnectAndPreservesOrderedFailureWrites() {
        for(error in listOf(false,true)) for(initial in listOf(false,true))
        for(atDelivery in listOf(false,true)) for(fault in 0..2) {
            val state=com.rabie.tv2.domain.sources.StalkerSessionState191()
            state.reconnectOnly=initial;state.token="keep-token";state.cookie="keep-cookie"
            var success:((String)->Unit)?=null;var failure:(()->Unit)?=null
            val events=arrayListOf<String>()
            state.settings191("raw/",{url,s,e ->
                assertEquals("raw//server/load.php?type=stb&action=get_settings&JsHttpRequest=1-xml",url)
                success=s;failure=e
            },{events.add("finish:"+state.reconnectOnly);if(fault==1)throw IllegalStateException("finish")},
              {events.add("content:"+state.reconnectOnly);if(fault==2)throw IllegalStateException("content")})
            state.reconnectOnly=atDelivery
            val outcome=runCatching {if(error)failure!!() else success!!("ignored")}
            assertEquals(listOf(if(atDelivery)"finish:false" else "content:false"),events)
            assertFalse(state.reconnectOnly)
            assertEquals((atDelivery && fault==1)||(!atDelivery && fault==2),outcome.isFailure)
            assertEquals("keep-token",state.token);assertEquals("keep-cookie",state.cookie)
        }
    }
    @Test fun settingsOwnerDoesNotAddSingleCompletionGuardOrCatchRequestFailures() {
        val state=com.rabie.tv2.domain.sources.StalkerSessionState191();state.reconnectOnly=true
        val events=arrayListOf<String>();var ok:((String)->Unit)?=null;var bad:(()->Unit)?=null
        state.settings191("base",{_,s,e->ok=s;bad=e},{events.add("finish")},{events.add("content")})
        ok!!("one");bad!!();ok!!("three")
        assertEquals(listOf("finish","content","content"),events)
        val error=IllegalStateException("dispatch")
        val result=runCatching {state.settings191("base",{_,_,_->throw error},{events.add("unexpected")},{events.add("unexpected")})}
        assertSame(error,result.exceptionOrNull());assertEquals(3,events.size)
    }
    @Test fun sharedHeaderSetupPreserves191OrderIdentityAndPartialWrites() {
        for (missingHost in listOf(false,true)) for (fault in 0..6) {
            fun state()=com.rabie.tv2.domain.sources.StalkerSessionState191().apply {
                headers=object:LinkedHashMap<String,String>() {
                    var writes=0
                    override fun put(key:String,value:String):String? {
                        writes++;if(writes==fault)throw IllegalStateException(key)
                        return super.put(key,value)
                    }
                }
            }
            val actual=state();val frozen=state();val identity=actual.headers
            val host=if(missingHost)null else "host:8080";val base="raw/base/"
            val a=runCatching {actual.configureHeaders191(host,base)}
            val b=runCatching { frozen.headers.put(      "User-Agent"      ,       "Mozilla/5.0 (QtEmbedded; U; Linux; C) AppleWebKit/534.12 (KHTML, like Gecko) Safari/534.12"      ); frozen.headers.put(      "Accept"      ,       "*/*"      ); frozen.headers.put(      "Accept-Language"      ,       "ar,en;q=0.9"      ); frozen.headers.put(      "X-User-Agent"      ,       "Model: MAG250; Link: WiFi"      ); frozen.headers.put(      "Host"      , host!!); frozen.headers.put(      "Referer"      , base +       "/"      ) }
            assertEquals(b.exceptionOrNull()?.javaClass,a.exceptionOrNull()?.javaClass)
            assertEquals(frozen.headers.entries.toList(),actual.headers.entries.toList())
            assertSame(identity,actual.headers)
        }
    }
    @Test fun headerSetupDoesNotClearExistingAuthorizationOrChangeSessionFields() {
        val state=com.rabie.tv2.domain.sources.StalkerSessionState191()
        state.headers["Authorization"]="Bearer previous";state.token="token";state.cookie="cookie"
        state.configureHeaders191("host","base")
        assertEquals("Bearer previous",state.headers["Authorization"])
        assertEquals("token",state.token);assertEquals("cookie",state.cookie)
        assertEquals("base/",state.headers["Referer"])
    }
    @Test fun sharedPortalPathMatches191SinglePassSuffixOrder() {
        fun frozen(path:String):String { var cleanPath: String? = path; if (cleanPath!!.endsWith(      "/"      )) cleanPath = cleanPath!!.substring(0, cleanPath!!.length - 1); if (cleanPath!!.endsWith(      "/c"      )) cleanPath = cleanPath!!.substring(0, cleanPath!!.length - 2); if (cleanPath!!.endsWith(      "/c/"      )) cleanPath = cleanPath!!.substring(0, cleanPath!!.length - 3); return cleanPath!! }
        val paths=arrayListOf("", "/", "/c", "/c/", "/c//", "/c/c/", "/portal.php", "/C/", "/%63/", "//", "relative/c/")
        var level=listOf("")
        repeat(4) {
            level=level.flatMap { prefix -> listOf("/","c","C","/c/",".php","%2f"," ").map { prefix+it } }
            paths.addAll(level)
        }
        for(path in paths) assertEquals(path,frozen(path),com.rabie.tv2.domain.sources.StalkerPortalEndpoint.cleanPortalPath191(path))
        assertEquals("",com.rabie.tv2.domain.sources.StalkerPortalEndpoint.cleanPortalPath191("/c/"))
        assertEquals("",com.rabie.tv2.domain.sources.StalkerPortalEndpoint.cleanPortalPath191("/c//"))
    }
    @Test fun sharedMacFormatterMatchesFrozen191WithoutNewNormalization() {
        fun frozen(mac:String):String? { var macClean: String = mac.replace(Regex(      "[^0-9A-F]"      ),     ""      ); if(macClean.length!=12)return null;return macClean.replace(Regex(      "(.{2})(?!$)"      ),     "$1:"      ) }
        val values=arrayListOf("", "00:11:22:33:44:55", "aa:bb:cc:dd:ee:ff", "AABBCCDDEEFF", " AA-BB-CC-DD-EE-FF ", "0011223344556", "GG001122334455GG", "１２３４５６７８９０１２", "aA:bB:cC:dD:eE:fF")
        val random=java.util.Random(191)
        val alphabet="0123456789ABCDEFabcdefGg:- /%\t"
        repeat(2000) {
            val value=StringBuilder()
            repeat(random.nextInt(40)){value.append(alphabet[random.nextInt(alphabet.length)])}
            values.add(value.toString())
        }
        for(value in values) assertEquals(value,frozen(value),com.rabie.tv2.domain.sources.StalkerPortalEndpoint.formatMac191(value))
        assertNull(com.rabie.tv2.domain.sources.StalkerPortalEndpoint.formatMac191("aa:bb:cc:dd:ee:ff"))
        assertEquals("AA:BB:CC:DD:EE:FF",com.rabie.tv2.domain.sources.StalkerPortalEndpoint.formatMac191("AABBCCDDEEFF"))
    }
    @Test fun endpointTransitionMatches191WritesWithoutResettingOtherSessionState() {
        val bases=listOf("", "http://host", "http://host/", "http://host:8080/c", "raw?query", " قيمة ")
        val addresses=listOf("", "00:11:22:33:44:55", "aa:bb:cc:dd:ee:ff", " raw;address ")
        for(base in bases) for(address in addresses) for(reconnecting in listOf(false,true)) {
            fun state()=com.rabie.tv2.domain.sources.StalkerSessionState191().apply {
                token="old-token";cookie="old-cookie";basePath="old-base";mac="old-mac"
                reconnectOnly=reconnecting;headers["Authorization"]="old-auth"
            }
            val actual=state();val frozen=state();val headerIdentity=actual.headers
            actual.configureEndpoint191(base,address)
            frozen.basePath=base;frozen.mac=address
            frozen.cookie="mac="+address+"; stb_lang=ar; timezone=Europe/London"
            assertEquals(listOf(frozen.basePath,frozen.mac,frozen.cookie,frozen.token,frozen.reconnectOnly),
                listOf(actual.basePath,actual.mac,actual.cookie,actual.token,actual.reconnectOnly))
            assertSame(headerIdentity,actual.headers);assertEquals(frozen.headers,actual.headers)
            val readCurrent={ actual.cookie }
            actual.configureEndpoint191("next", "next-mac")
            assertEquals("mac=next-mac; stb_lang=ar; timezone=Europe/London",readCurrent())
        }
    }
    @Test fun reconnectGateMatches191ShortCircuitAndExceptionOrder() {
        for(force in listOf(false,true)) for(server in listOf(false,true))
        for(active in listOf(false,true)) for(hasBase in listOf(false,true))
        for(hasToken in listOf(false,true)) for(fault in 0..3) {
            fun run(actual:Boolean):List<Any?> {
                val state=com.rabie.tv2.domain.sources.StalkerSessionState191()
                state.reconnectOnly=active;state.basePath=if(hasBase)"base" else "";state.token=if(hasToken)"token" else ""
                state.mac="mac";state.cookie="cookie";state.headers["Authorization"]="old"
                val events=arrayListOf<String>()
                fun step(name:String,n:Int){events.add(name);if(fault==n)throw IllegalStateException(name)}
                val isServer={step("server",1);server}
                val clearCache={step("clearCache:token="+state.token,2)}
                val prepare={step("connect:token="+state.token,3);com.rabie.tv2.domain.sources.StalkerPortalEndpoint.Endpoint("next-base","host","next-mac")}
                val start={_:String,_:String->Unit}
                val result=runCatching {
                    if(actual)state.reconnect191(force,isServer,clearCache,prepare,start)
                    else {
                        fun frozen() {try {
                            if(!isServer())return
                            if(state.reconnectOnly)return
                            if(!force && state.basePath.isNotEmpty() && state.token.isNotEmpty())return
                            if(force){state.token="";clearCache()}
                            val endpoint=prepare()?:return
                            state.prepareReconnect191(endpoint.base,endpoint.mac,endpoint.host)
                            start(endpoint.base,endpoint.mac)
                        }catch(e:Exception){state.reconnectOnly=false}}
                        frozen()
                    }
                }
                return listOf(events,state.token,state.basePath,state.mac,state.cookie,state.reconnectOnly,
                    state.headers.toMap(),result.exceptionOrNull()?.javaClass?.name)
            }
            assertEquals(run(false),run(true))
        }
    }
    @Test fun reconnectOwnerReadsStateAfterServerCheckAndKeepsForcedPartialTokenClear() {
        val state=com.rabie.tv2.domain.sources.StalkerSessionState191()
        var calls=0
        state.reconnect191(false,{state.basePath="base";state.token="ready";true},{error("unexpected clear")},{calls++;null},{_,_->calls++})
        assertEquals(0,calls)
        state.reconnect191(true,{true},{throw IllegalStateException("cache")},{calls++;null},{_,_->calls++})
        assertEquals("",state.token);assertEquals("base",state.basePath);assertFalse(state.reconnectOnly);assertEquals(0,calls)
    }
    @Test fun reconnectPreparationPreserves191PartialStateAndHeaderFailureOrder() {
        for (initial in listOf(false,true)) for (nullHost in listOf(false,true)) for (fault in 0..7) {
            fun run(actual:Boolean):List<Any?> {
                val state=com.rabie.tv2.domain.sources.StalkerSessionState191()
                val events=arrayListOf<String>()
                state.headers=object:LinkedHashMap<String,String>() {
                    var armed=false;var writes=0
                    init { super.put("Authorization","old");armed=true }
                    override fun clear() {events.add("clear");if(fault==1)throw IllegalStateException("clear");super.clear()}
                    override fun put(key:String,value:String):String? {
                        if(armed){events.add("put:"+key);writes++;if(fault==writes+1)throw IllegalStateException(key)}
                        return super.put(key,value)
                    }
                }
                state.token="old-token";state.basePath="old-base";state.mac="old-mac";state.cookie="old-cookie"
                state.reconnectOnly=initial;val identity=state.headers
                val host=if(nullHost)null else "host:80"
                val result=runCatching {
                    if(actual)state.prepareReconnect191("raw/base/","AA:BB",host)
                    else {
                        state.configureEndpoint191("raw/base/","AA:BB")
                        state.headers.clear()
                        state.configureHeaders191(host,"raw/base/")
                        state.reconnectOnly=true
                    }
                }
                assertSame(identity,state.headers)
                return listOf(events,state.basePath,state.mac,state.cookie,state.token,state.reconnectOnly,
                    state.headers.entries.map{it.key to it.value},result.exceptionOrNull()?.javaClass?.name)
            }
            assertEquals(run(false),run(true))
        }
    }
    @Test fun bootstrapUsesExistingEndpointPreparerWithOriginalReadOrderAndErrors() {
        for(pathValue in listOf<String?>(null,"","/","/c/","/c//","/AA-BB-CC-DD-EE-FF/c","/portal.php"))
        for(query in listOf<String?>(null,"","aa:bb:cc:dd:ee:ff","invalid"," AA-BB-CC-DD-EE-FF "))
        for(hostValue in listOf<String?>(null,"host")) for(portValue in listOf(-1,8080)) for(fault in 0..7) {
            fun run(actual:Boolean):Pair<List<String>,List<Any?>> {
                val events=arrayListOf<String>();var reads=0
                fun read(name:String){events.add(name);reads++;if(reads==fault)throw IllegalStateException(name)}
                val parse:(String)->com.rabie.tv2.domain.sources.StalkerPortalEndpoint.Address={input ->
                    read("parse:"+input)
                    object:com.rabie.tv2.domain.sources.StalkerPortalEndpoint.Address {
                        override val host:String? get(){read("host");return hostValue}
                        override val port:Int get(){read("port");return portValue}
                        override val scheme:String? get(){read("scheme");return "http"}
                        override val path:String? get(){read("path");return pathValue}
                        override fun queryParameter(name:String):String? {read("query:"+name);return query}
                    }
                }
                val portalUrl="raw-original-input"
                val result=runCatching {
                    var host:String?=null;var base:String?=null;var mac:String?=null
                    if(actual){ val endpoint = com.rabie.tv2.domain.sources.StalkerPortalEndpoint.prepare(portalUrl) { input -> adaptedPlatformAddress191(input, parse) }; host = endpoint.host; base = endpoint.base; mac = endpoint.mac; }
                    else { val uri = parse(portalUrl); host = uri.host; if (uri.port != -1) host +=       ":"       + uri.port; base = uri.scheme +       "://"       + host; var path: String? = uri.path; if (path != null && !path!!.isEmpty() && !path!!.equals(      "/"      )) { base += com.rabie.tv2.domain.sources.StalkerPortalEndpoint.cleanPortalPath191(path); }; mac = uri.queryParameter(      "mac"      ); if (mac == null || mac.isEmpty()) { var parts: List<String> = path!!.split(      "/"      ); for (part in parts) if (part.matches(Regex("^([0-9A-Fa-f]{2}[:-]){5}([0-9A-Fa-f]{2})$"))) { mac = part; break; } }; if (mac == null || mac.isEmpty()) throw Exception(      "⚠️ عنوان MAC غير موجود"      ); mac = mac.toUpperCase(); mac = com.rabie.tv2.domain.sources.StalkerPortalEndpoint.formatMac191(mac) ?: throw Exception(      "⚠️ عنوان MAC غير صالح"      ); }
                    listOf(host,base,mac)
                }
                // On failure the original caller only observes the exception, not partially assigned locals.
                val error=result.exceptionOrNull()
                return events to listOf(result.getOrNull(),error?.javaClass?.name,
                    if(error is NullPointerException)null else error?.message)
            }
            assertEquals(run(false),run(true))
        }
    }
    @Test fun reconnectEndpointParserPreservesLegacyReadOrderAndFailurePolicies() {
        for(pathValue in listOf<String?>(null,"","/","/c//","/portal/c/"))
        for(initialMac in listOf<String?>(null, "", " ", "00:11:22:33:44:55", "aabbccddeeff", "invalid"))
        for(hostValue in listOf<String?>(null,"host")) for(portValue in listOf(-1,8080)) for(fault in 0..8) {
            fun run(actual:Boolean):Pair<List<String>,List<Any?>> {
                val events=arrayListOf<String>();var reads=0
                fun read(name:String){events.add(name);reads++;if(reads==fault)throw IllegalStateException(name)}
                val parse:(String)->com.rabie.tv2.domain.sources.StalkerReconnectEndpoint.Address={input ->
                    read("parse:"+input)
                    object:com.rabie.tv2.domain.sources.StalkerReconnectEndpoint.Address {
                        override val host:String? get(){read("host");return hostValue}
                        override val port:Int get(){read("port");return portValue}
                        override val scheme:String? get(){read("scheme");return "http"}
                        override val path:String? get(){read("path");return pathValue}
                    }
                }
                val url="http://portal.test/portal/c/?ignored=value"
                fun frozen():com.rabie.tv2.domain.sources.StalkerReconnectEndpoint.Endpoint? {
                    var source=url;val query=source.indexOf('?');if(query>=0)source=source.substring(0,query)
                    val mac=initialMac?.trim()?.toUpperCase() ?: ""
                    val address=parse(source);var host=address.host ?: return null
                    if(address.port != -1)host += ":"+address.port
                    var base=address.scheme.toString()+"://"+host
                    val path=address.path
                    if(path!=null&&path.isNotEmpty()&&path!="/")base+=com.rabie.tv2.domain.sources.StalkerPortalEndpoint.cleanPortalPath191(path)
                    val normalized=com.rabie.tv2.domain.sources.StalkerPortalEndpoint.formatMac191(mac) ?: return null
                    return com.rabie.tv2.domain.sources.StalkerReconnectEndpoint.Endpoint(base,host,normalized)
                }
                val result=runCatching {
                    if(actual)com.rabie.tv2.domain.sources.StalkerReconnectEndpoint.prepare(url,initialMac,parse) else frozen()
                }
                val error=result.exceptionOrNull()
                return events to listOf(result.getOrNull(),error?.javaClass?.name,
                    if(error is NullPointerException)null else error?.message)
            }
            assertEquals(run(false),run(true))
        }
    }
    @Test fun bootstrapFlowPreserves191OrderOfflineDispatchAndParseOnlyCatch() {
        for(network in listOf(false,true)) for(queued in listOf(false,true)) for(fault in 0..9) {
            fun run(actual:Boolean):List<String> {
                val events=arrayListOf<String>();val work=arrayListOf<()->Unit>()
                fun step(name:String,id:Int){events.add(name);if(fault==id)throw IllegalStateException(name)}
                val state=com.rabie.tv2.domain.sources.StalkerSessionState191()
                state.headers=object:LinkedHashMap<String,String>() {
                    override fun clear(){step("clear",5);super.clear()}
                }
                val online={step("online",1);network}
                val offline={step("dispatchOffline",2);val job:()->Unit={step("offlineUi",3);events.add("schedule:2000");Unit};if(queued)work.add(job)else job();Unit}
                val loading={step("loading",4)};val clear={state.clearCredentials191()};val debug={step("debug",6)}
                val prepare={step("parse",7);com.rabie.tv2.domain.sources.StalkerPortalEndpoint.Endpoint("endpoint","host","mac")}
                val invalid={e:Exception->step("invalid:"+e.message,8)}
                val connect={value:String,_:String->step("connect:"+value,9)}
                val result=runCatching {
                    if(actual)state.bootstrap191(online,offline,loading,debug,prepare,invalid,connect,{},{})
                    else {
                        fun frozen() {
                            if(!online()){offline();return}
                            loading();clear();debug()
                            val value:com.rabie.tv2.domain.sources.StalkerPortalEndpoint.Endpoint
                            try {value=prepare()}catch(e:Exception){invalid(e);return}
                            state.prepareInitial191(value.base,value.mac,value.host)
                            connect(value.base,value.mac)
                        }
                        frozen()
                    }
                }
                events.add("result:"+result.exceptionOrNull()?.message)
                for(job in work){val delivered=runCatching{job()};events.add("delivery:"+delivered.exceptionOrNull()?.message)}
                return events
            }
            assertEquals(run(false),run(true))
        }
    }
    @Test fun reconnectPublicationKeeps191LazyReadsPartialWritesAndCatchScope() {
        for(initialMode in listOf("movie","series","live")) for(listReady in listOf(false,true))
        for(adapterReady in listOf(false,true)) for(empty in listOf(false,true)) for(fault in 0..9) {
            fun run(actual:Boolean):Pair<List<String>,Boolean> {
                val events=arrayListOf<String>();var pending=false;var modeValue=initialMode
                fun step(name:String,id:Int){events.add(name);if(fault==id)throw IllegalStateException(name)}
                val mode={step("mode:"+modeValue,1);modeValue}
                val ready={step("list",2);listReady};val adapter={step("adapter",3);adapterReady}
                val isEmpty={step("empty",4);empty}
                val mark={step("mark",5);pending=true;modeValue="changed-after-mark"}
                val setMode={step("set:"+modeValue,6)};val save={step("save",7)}
                if(actual)com.rabie.tv2.domain.sources.StalkerReconnectTopUp.publishTopUp191(mode,ready,adapter,isEmpty,mark,setMode,save)
                else {try {
                    if((mode().equals("movie") || mode().equals("series")) && ready() && adapter() && isEmpty()) {
                        mark();setMode()
                    }
                    save()
                }catch(e:Exception){}}
                return events to pending
            }
            assertEquals(run(false),run(true))
        }
    }
    @Test fun sharedPlatformAddressAdapterKeepsParseEagerAndGettersLazy() {
        val events=arrayListOf<String>()
        var currentHost="first"
        val parser:(String)->com.rabie.tv2.domain.sources.StalkerPortalEndpoint.Address={ input ->
            events.add("parse:"+input)
            object:com.rabie.tv2.domain.sources.StalkerPortalEndpoint.Address {
                override val host:String? get(){events.add("host");return currentHost}
                override val port:Int get(){events.add("port");return 8080}
                override val scheme:String? get(){events.add("scheme");return "http"}
                override val path:String? get(){events.add("path");return "/c/"}
                override fun queryParameter(name:String):String? {events.add("query:"+name);return name}
            }
        }
        val address=adaptedPlatformAddress191("raw?mac=value",parser)
        assertEquals(listOf("parse:raw?mac=value"),events)
        currentHost="second";assertEquals("second",address.host);assertEquals("second",address.host)
        assertEquals(8080,address.port);assertEquals("http",address.scheme);assertEquals("/c/",address.path)
        assertEquals("mac",address.queryParameter("mac"))
        assertEquals(listOf("parse:raw?mac=value","host","host","port","scheme","path","query:mac"),events)
    }
    @Test fun sharedEndpointRulesDoNotMergeBootstrapAndReconnectPolicies() {
        fun parse(input:String)=object:com.rabie.tv2.domain.sources.StalkerPortalEndpoint.Address {
            override val host:String?="host";override val port=-1;override val scheme="http"
            override val path="/AA-BB-CC-DD-EE-FF/c/"
            override fun queryParameter(name:String):String?=null
        }
        val first=com.rabie.tv2.domain.sources.StalkerPortalEndpoint.prepare("raw",::parse)
        assertEquals("AA:BB:CC:DD:EE:FF",first.mac)
        val reconnectParser:(String)->com.rabie.tv2.domain.sources.StalkerReconnectEndpoint.Address={input ->
            val address=parse(input)
            object:com.rabie.tv2.domain.sources.StalkerReconnectEndpoint.Address {
                override val host:String? get()=address.host
                override val port:Int get()=address.port
                override val scheme:String? get()=address.scheme
                override val path:String? get()=address.path
            }
        }
        assertNull(com.rabie.tv2.domain.sources.StalkerReconnectEndpoint.prepare("raw","",reconnectParser))
        val reconnect=com.rabie.tv2.domain.sources.StalkerReconnectEndpoint.prepare("raw","AA-BB-CC-DD-EE-FF",reconnectParser)!!
        assertEquals(first.base,reconnect.base);assertEquals(first.mac,reconnect.mac)
    }
    @Test fun sourceStateAccessorsKeepDefaultsBothDirectionsAndScreenIsolation() {
        val screen=SourceStateScreen191();val other=SourceStateScreen191();val state=screen.stalkerSessionState
        assertNotSame(state,other.stalkerSessionState)
        assertEquals("", screen.stalkerAcceptedApi);screen.stalkerAcceptedApi="changed-acceptedApi";assertEquals("changed-acceptedApi",state.acceptedApi)
        state.acceptedApi="";assertEquals("",screen.stalkerAcceptedApi);assertEquals("",other.stalkerAcceptedApi)
        assertEquals("", screen.stalkerApiServer);screen.stalkerApiServer="changed-apiServer";assertEquals("changed-apiServer",state.apiServer)
        state.apiServer="";assertEquals("",screen.stalkerApiServer);assertEquals("",other.stalkerApiServer)
        assertEquals("", screen.stalkerApiRoot);screen.stalkerApiRoot="changed-apiRoot";assertEquals("changed-apiRoot",state.apiRoot)
        state.apiRoot="";assertEquals("",screen.stalkerApiRoot);assertEquals("",other.stalkerApiRoot)
        assertEquals("", screen.stalkerApiMac);screen.stalkerApiMac="changed-apiMac";assertEquals("changed-apiMac",state.apiMac)
        state.apiMac="";assertEquals("",screen.stalkerApiMac);assertEquals("",other.stalkerApiMac)
        assertEquals(true, screen.stalkerCatalogueHealthy9);screen.stalkerCatalogueHealthy9=false;assertEquals(false,state.catalogueHealthy)
        state.catalogueHealthy=true;assertEquals(true,screen.stalkerCatalogueHealthy9);assertEquals(true,other.stalkerCatalogueHealthy9)
        assertEquals(false, screen.stalkerCatalogueComplete9);screen.stalkerCatalogueComplete9=true;assertEquals(true,state.catalogueComplete)
        state.catalogueComplete=false;assertEquals(false,screen.stalkerCatalogueComplete9);assertEquals(false,other.stalkerCatalogueComplete9)
        assertEquals(false, screen.stalkerCataloguePartial185);screen.stalkerCataloguePartial185=true;assertEquals(true,state.cataloguePartial)
        state.cataloguePartial=false;assertEquals(false,screen.stalkerCataloguePartial185);assertEquals(false,other.stalkerCataloguePartial185)
    }
    @Test fun sourceRetirementResetsOnlyOriginalFieldsAndRetainsCurrentReaders() {
        val screen=SourceStateScreen191();val state=screen.stalkerSessionState
        val headers=state.headers;headers["Authorization"]="keep"
        state.token="token";state.cookie="cookie";state.basePath="base";state.mac="mac";state.reconnectOnly=true
        screen.stalkerAcceptedApi="api";screen.stalkerApiServer="server";screen.stalkerApiRoot="root";screen.stalkerApiMac="address"
        screen.stalkerCatalogueHealthy9=false;screen.stalkerCataloguePartial185=true;screen.stalkerCatalogueComplete9=true
        val read={listOf(screen.stalkerAcceptedApi,screen.stalkerApiServer,screen.stalkerApiRoot,screen.stalkerApiMac)}
        state.clearAcceptedEndpoint191()
        assertEquals(listOf("","","",""),read())
        assertFalse(screen.stalkerCatalogueHealthy9);assertTrue(screen.stalkerCataloguePartial185);assertTrue(screen.stalkerCatalogueComplete9)
        state.resetCatalogueHealth191()
        assertTrue(screen.stalkerCatalogueHealthy9);assertFalse(screen.stalkerCataloguePartial185);assertFalse(screen.stalkerCatalogueComplete9)
        assertEquals(listOf("token","cookie","base","mac"),listOf(state.token,state.cookie,state.basePath,state.mac))
        assertTrue(state.reconnectOnly);assertSame(headers,state.headers);assertEquals("keep",headers["Authorization"])
    }
    @Test fun acceptedEndpointResolutionKeeps191IdentityAndFallbackRules() {
        for(base in listOf<String?>(null,"","http://host/","http://host/portal.php","raw?query"))
        for(serverMatch in listOf(false,true)) for(rootMatch in listOf(false,true))
        for(macMatch in listOf(false,true)) for(api in listOf(""," ","accepted/raw?token=x")) {
            val screen=SourceStateScreen191()
            screen.activeServerId="current";screen.stalkerMac="current-mac";screen.stalkerBasePath="default-root"
            screen.stalkerApiServer=if(serverMatch)"current" else "other"
            screen.stalkerApiRoot=if(rootMatch)base.orEmpty() else "other-root"
            screen.stalkerApiMac=if(macMatch)"current-mac" else "other-mac"
            screen.stalkerAcceptedApi=api
            assertEquals(screen.frozenApi191(base),screen.stalkerApi9(base))
            assertEquals(screen.frozenApi191(),screen.stalkerApi9())
        }
    }
    @Test fun acceptedEndpointUsesCurrentFieldsAfterServerSupplierWithoutSnapshotting() {
        val state=com.rabie.tv2.domain.sources.StalkerSessionState191()
        state.apiServer="server";state.apiRoot="old";state.apiMac="old";state.mac="old";state.acceptedApi="old"
        var reads=0
        val result=state.api191("new-root") {
            reads++;state.apiRoot="new-root";state.apiMac="new-mac";state.mac="new-mac";state.acceptedApi="new-api"
            "server"
        }
        assertEquals(1,reads);assertEquals("new-api",result)
        assertEquals("fallback/server/load.php",state.api191("fallback"){"other-server"})
    }
    @Test fun handshakeOwnerKeepsPartialTokenWriteAndRetryWhenHeaderAcceptanceThrows() {
        val state=com.rabie.tv2.domain.sources.StalkerSessionState191()
        state.headers=object:LinkedHashMap<String,String>() {
            override fun put(key:String,value:String):String? {throw IllegalStateException("headers")}
        }
        var retry=0;var profile=0
        state.handshake191("base",0,{_,ok,_->ok("raw")},{"accepted-token"},
            {_,_,_->profile++},{},{},{delay,_->assertEquals(500L,delay);retry++},{fail("unexpected exhausted")})
        assertEquals("accepted-token",state.token);assertEquals(1,retry);assertEquals(0,profile)
        assertTrue(state.headers.isEmpty())
    }
    @Test fun bootstrapOwnerClearFailureKeepsOriginalPartialWritesOutsideParseCatch() {
        val state=com.rabie.tv2.domain.sources.StalkerSessionState191()
        state.token="old-token";state.cookie="old-cookie";state.basePath="keep-base";state.mac="keep-mac";state.reconnectOnly=true
        val error=IllegalStateException("clear")
        state.headers=object:LinkedHashMap<String,String>() {override fun clear(){throw error}}
        val events=arrayListOf<String>()
        val result=runCatching {state.bootstrap191({true},{events.add("offline")},{events.add("loading")},
            {events.add("debug")},{events.add("parse");com.rabie.tv2.domain.sources.StalkerPortalEndpoint.Endpoint("endpoint","host","mac")},{events.add("invalid")},{_,_->events.add("connect")},{},{})}
        assertSame(error,result.exceptionOrNull());assertEquals(listOf("loading"),events)
        assertEquals("",state.token);assertEquals("",state.cookie);assertEquals("keep-base",state.basePath)
        assertEquals("keep-mac",state.mac);assertTrue(state.reconnectOnly)
    }
    @Test fun sourceRetirementKeeps191OrderingAndFailuresBeforeNetworkGate() {
        for(network in listOf(false,true)) for(fault in 0..5) {
            fun run(actual:Boolean):List<Any?> {
                val state=com.rabie.tv2.domain.sources.StalkerSessionState191()
                state.acceptedApi="old-api";state.apiServer="old-server";state.apiRoot="old-root";state.apiMac="old-mac"
                state.catalogueHealthy=false;state.cataloguePartial=true;state.catalogueComplete=true
                state.token="token";state.cookie="cookie";state.basePath="base";state.mac="mac"
                val events=arrayListOf<String>()
                fun step(name:String,n:Int){events.add(name);if(fault==n)throw IllegalStateException(name)}
                val retire={
                    events.add("identity:"+listOf(state.acceptedApi,state.apiServer,state.apiRoot,state.apiMac))
                    events.add("health:"+listOf(state.catalogueHealthy,state.cataloguePartial,state.catalogueComplete))
                    step("cancelHost",1);step("clearLive",2)
                }
                val pages={
                    events.add("pages-health:"+listOf(state.catalogueHealthy,state.cataloguePartial,state.catalogueComplete))
                    step("movieReset",3);step("seriesReset",4)
                }
                val online={step("online",5);network}
                val offline={events.add("offline");Unit};val loading={events.add("loading");Unit}
                val debug={events.add("debug");Unit};val prepare={events.add("prepare");com.rabie.tv2.domain.sources.StalkerPortalEndpoint.Endpoint("endpoint","host","mac")}
                val invalid={_:Exception->events.add("invalid");Unit};val connect={_:String,_:String->events.add("connect");Unit}
                val result=runCatching {
                    if(actual)state.bootstrap191(online,offline,loading,debug,prepare,invalid,connect,retire,pages)
                    else {
                        state.acceptedApi="";state.apiServer="";state.apiRoot="";state.apiMac=""
                        retire()
                        state.catalogueHealthy=true;state.cataloguePartial=false;state.catalogueComplete=false
                        pages()
                        fun frozen() {
                            if(!online()){offline();return}
                            loading();state.clearCredentials191();debug()
                            val endpoint=try{prepare()}catch(e:Exception){invalid(e);return}
                            state.prepareInitial191(endpoint.base,endpoint.mac,endpoint.host)
                            connect(endpoint.base,endpoint.mac)
                        }
                        frozen()
                    }
                }
                return listOf(events,state.acceptedApi,state.catalogueHealthy,state.cataloguePartial,state.catalogueComplete,
                    state.token,state.cookie,state.basePath,state.mac,result.exceptionOrNull()?.message)
            }
            assertEquals(run(false),run(true))
        }
    }
    @Test fun initialSessionPreparationKeeps191PartialWritesWithoutExtraClearOrReconnectChange() {
        for(initialFlag in listOf(false,true)) for(nullHost in listOf(false,true)) for(fault in 0..6) {
            fun run(actual:Boolean):List<Any?> {
                val state=com.rabie.tv2.domain.sources.StalkerSessionState191()
                val events=arrayListOf<String>()
                state.token="keep-token";state.reconnectOnly=initialFlag;state.acceptedApi="keep-api"
                state.headers=object:LinkedHashMap<String,String>() {
                    var writes=0
                    init {super.put("Authorization","keep-auth")}
                    override fun clear(){throw AssertionError("initial setup must not clear headers")}
                    override fun put(key:String,value:String):String? {
                        events.add(key);writes++;if(writes==fault)throw IllegalStateException(key)
                        return super.put(key,value)
                    }
                }
                val identity=state.headers;val host=if(nullHost)null else "host:8080"
                val result=runCatching {
                    if(actual)state.prepareInitial191("raw/base/","AA:BB",host)
                    else {state.configureEndpoint191("raw/base/","AA:BB");state.configureHeaders191(host,"raw/base/")}
                }
                assertSame(identity,state.headers)
                return listOf(events,state.basePath,state.mac,state.cookie,state.token,state.reconnectOnly,state.acceptedApi,
                    state.headers.entries.map{it.key to it.value},result.exceptionOrNull()?.javaClass?.name)
            }
            assertEquals(run(false),run(true))
        }
    }
    @Test fun pendingContentCounterKeeps191IdentityDirectionsAndPerScreenDefaults() {
        val screen=SourceStateScreen191();val other=SourceStateScreen191();val state=screen.stalkerSessionState
        assertEquals(0,screen.stalkerSessionState.pendingContent.get());assertSame(state.pendingContent,screen.stalkerSessionState.pendingContent)
        assertNotSame(screen.stalkerSessionState.pendingContent,other.stalkerSessionState.pendingContent)
        val fromScreen=java.util.concurrent.atomic.AtomicInteger(3)
        screen.stalkerSessionState.pendingContent=fromScreen;assertSame(fromScreen,state.pendingContent)
        val fromState=java.util.concurrent.atomic.AtomicInteger(10)
        state.pendingContent=fromState;assertSame(fromState,screen.stalkerSessionState.pendingContent)
        screen.stalkerSessionState.pendingContent.set(7);assertEquals(6,state.pendingContent.decrementAndGet())
        assertEquals(0,other.stalkerSessionState.pendingContent.get())
    }
    @Test fun pendingContentLateReadersAndCredentialResetsKeep191ReplacementSemantics() {
        val screen=SourceStateScreen191();val state=screen.stalkerSessionState
        screen.stalkerSessionState.pendingContent.set(3);val original=screen.stalkerSessionState.pendingContent
        val pending={screen.stalkerSessionState.pendingContent.decrementAndGet()}
        state.pendingContent=java.util.concurrent.atomic.AtomicInteger(10)
        assertEquals(9,pending());assertEquals(3,original.get())
        assertEquals(2,original.decrementAndGet())
        val current=state.pendingContent
        state.clearCredentials191();state.clearAcceptedEndpoint191();state.resetCatalogueHealth191()
        assertSame(current,screen.stalkerSessionState.pendingContent);assertEquals(9,screen.stalkerSessionState.pendingContent.get())
    }
    @Test fun handshakeRetryLimitDefaultsAndPendingRetriesReadCurrentSessionValue() {
        val first=com.rabie.tv2.domain.sources.StalkerSessionState191()
        val second=com.rabie.tv2.domain.sources.StalkerSessionState191()
        assertEquals(3,first.maxRetries);first.maxRetries=1;assertEquals(3,second.maxRetries)
        val old=SessionWireScreen191(false);val now=SessionWireScreen191(false)
        old.frozenPerformHandshake191("base","mac",0);now.performHandshake("base","mac",0)
        old.requestQueue[0].error("network");now.requestQueue[0].error("network")
        old.MAX_RETRIES=1;now.stalkerSessionState.maxRetries=1
        old.scheduled.removeAt(0)();now.scheduled.removeAt(0)()
        assertEquals(1,old.requestQueue.size);assertEquals(1,now.requestQueue.size)
        assertEquals(old.snapshot(),now.snapshot())
        first.clearCredentials191();first.clearAcceptedEndpoint191();first.resetCatalogueHealth191()
        assertEquals(1,first.maxRetries)
    }
    @Test fun directRefreshIdentityCaptureRestoreMatchesOriginalWithoutTouchingCredentials() {
        for(api in listOf(""," ","accepted")) for(server in listOf("","server"))
        for(base in listOf("","root")) for(mac in listOf("","mac")) {
            fun run(actual:Boolean):List<String> {
                val screen=SourceStateScreen191();val state=screen.stalkerSessionState
                state.acceptedApi=api;state.apiServer=server;state.apiRoot=base;state.apiMac=mac
                state.token="keep-token";state.cookie="keep-cookie"
                val change={state.clearAcceptedEndpoint191();state.acceptedApi="replacement"}
                if(actual) {
                    val oldApi = screen.stalkerSessionState.acceptedApi; val oldApiRoot = screen.stalkerSessionState.apiRoot; val oldApiServer = screen.stalkerSessionState.apiServer; val oldApiMac = screen.stalkerSessionState.apiMac
                    change()
                    screen.stalkerSessionState.acceptedApi = oldApi; screen.stalkerSessionState.apiRoot = oldApiRoot; screen.stalkerSessionState.apiServer = oldApiServer; screen.stalkerSessionState.apiMac = oldApiMac
                }else {
                    val oldApi = screen.stalkerAcceptedApi; val oldApiRoot = screen.stalkerApiRoot; val oldApiServer = screen.stalkerApiServer; val oldApiMac = screen.stalkerApiMac
                    change()
                    screen.stalkerAcceptedApi = oldApi; screen.stalkerApiRoot = oldApiRoot; screen.stalkerApiServer = oldApiServer; screen.stalkerApiMac = oldApiMac
                }
                return listOf(state.acceptedApi,state.apiRoot,state.apiServer,state.apiMac,state.token,state.cookie)
            }
            assertEquals(run(false),run(true))
        }
    }
    @Test fun directRefreshHealthPredicateKeeps191MacGateAndCompletionIndependence() {
        for(macSource in listOf(false,true)) for(healthy in listOf(false,true))
        for(partial in listOf(false,true)) for(complete in listOf(false,true)) {
            val screen=SourceStateScreen191();val state=screen.stalkerSessionState
            state.catalogueHealthy=healthy;state.cataloguePartial=partial;state.catalogueComplete=complete
            val actual=macSource && (!screen.stalkerSessionState.catalogueHealthy || screen.stalkerSessionState.cataloguePartial)
            val frozen=macSource && (!screen.stalkerCatalogueHealthy9 || screen.stalkerCataloguePartial185)
            assertEquals(frozen,actual)
            assertEquals(macSource && (!healthy || partial),actual)
            assertEquals(listOf(healthy,partial,complete),listOf(state.catalogueHealthy,state.cataloguePartial,state.catalogueComplete))
        }
    }
    @Test fun interleavedSessionsAndOldCallbacksKeepFrozen191OwnershipAndOrdering() {
        for(queued in listOf(false,true)) for(reverse in listOf(false,true))
        for(replaceHeaders in listOf(false,true)) for(reconnectAtReply in listOf(false,true)) {
            val old=listOf(SessionWireScreen191(queued),SessionWireScreen191(queued))
            val now=listOf(SessionWireScreen191(queued),SessionWireScreen191(queued))
            assertNotSame(now[0].stalkerSessionState,now[1].stalkerSessionState)
            assertNotSame(now[0].stalkerHeaders,now[1].stalkerHeaders)
            fun compare() {for(i in 0..1) {
                assertEquals(old[i].snapshot(),now[i].snapshot())
                val a=old[i].stalkerSessionState;val b=now[i].stalkerSessionState
                assertEquals(listOf(a.basePath,a.mac,a.cookie,a.headers.toMap()),listOf(b.basePath,b.mac,b.cookie,b.headers.toMap()))
            }}
            for(i in 0..1) {
                old[i].stalkerSessionState.configureEndpoint191("base-$i","mac-$i")
                now[i].stalkerSessionState.configureEndpoint191("base-$i","mac-$i")
                old[i].frozenPerformHandshake191("base-$i","mac-$i",0)
                now[i].performHandshake("base-$i","mac-$i",0)
            }
            compare()
            val order=if(reverse)listOf(1,0) else listOf(0,1)
            for((index,i) in order.withIndex()) {
                val other=1-i;val untouched=now[other].snapshot()
                val response="{\"js\":{\"token\":\"token-$i\"}}"
                old[i].requestQueue[0].success(response);now[i].requestQueue[0].success(response)
                assertEquals(untouched,now[other].snapshot());compare()
                if(index==0) {
                    for(screen in listOf(old[i],now[i])) {
                        val state=screen.stalkerSessionState
                        state.clearCredentials191();state.clearAcceptedEndpoint191()
                        state.configureEndpoint191("replacement-base","replacement-mac")
                        if(replaceHeaders)state.headers=hashMapOf("X-New" to "replacement")
                        state.configureHeaders191("replacement-host","replacement-base")
                    }
                    compare()
                }
            }
            for(i in order.reversed()) {
                old[i].requestQueue[1].success("ignored-profile");now[i].requestQueue[1].success("ignored-profile")
                old[i].stalkerReconnectOnly=reconnectAtReply;now[i].stalkerReconnectOnly=reconnectAtReply
                old[i].requestQueue[2].success("ignored-settings");now[i].requestQueue[2].success("ignored-settings")
                // Original191 does not guard duplicate delivery: the second response reads the now-current flag.
                old[i].requestQueue[2].error("late-settings-error");now[i].requestQueue[2].error("late-settings-error")
                compare()
                // Nor does source reset revoke an already-issued callback: retain its original retry/failure behavior.
                old[i].requestQueue[0].error("late-handshake-error");now[i].requestQueue[0].error("late-handshake-error")
                old[i].MAX_RETRIES=1;now[i].stalkerSessionState.maxRetries=1
                old[i].scheduled.removeAt(0)();now[i].scheduled.removeAt(0)();compare()
                while(old[i].ui.isNotEmpty()) {old[i].ui.removeAt(0).run();now[i].ui.removeAt(0).run();compare()}
                assertTrue(now[i].events.contains("content:base-$i:mac-$i"))
            }
        }
    }
    @Test fun handshakeSchedulingKeepsOriginalRetryCatchBoundaryAndLateLimitRead() {
        for(networkError in listOf(false,true)) {
            val state=com.rabie.tv2.domain.sources.StalkerSessionState191()
            var schedules=0;var failed=0;var pending:(()->Unit)?=null
            val thrown=IllegalStateException("schedule")
            val result=runCatching {state.handshake191("base",0,
                {_,success,error->if(networkError)error()else success("raw")},{null},{_,_,_->fail("profile")},{},{},
                {delay,action->assertEquals(500L,delay);schedules++;if(schedules==1)throw thrown;pending=action},
                {failed++})}
            if(networkError){assertSame(thrown,result.exceptionOrNull());assertEquals(1,schedules)}
            else {
                assertTrue(result.isSuccess);assertEquals(2,schedules)
                state.maxRetries=1;pending!!();assertEquals(1,failed)
            }
        }
    }
    @Test fun profileOwnerRetriesAllThreePathsWithCurrentDispatchAndNoNewCatch() {
        val state=com.rabie.tv2.domain.sources.StalkerSessionState191()
        val requests=arrayListOf<Pair<String,String>>()
        val errors=arrayListOf<()->Unit>();var currentTag="first";var completed=0
        val thrown=IllegalStateException("settings")
        state.profile191("raw/",0,{url,_,error->requests.add(url to currentTag);errors.add(error)},
            {completed++;throw thrown})
        currentTag="second";errors[0]()
        currentTag="third";errors[1]()
        val outcome=runCatching{errors[2]()}
        assertSame(thrown,outcome.exceptionOrNull());assertEquals(1,completed)
        assertEquals(listOf("first","second","third"),requests.map{it.second})
        assertEquals(listOf("/server/load.php","/stalker_portal/server/load.php","/portal.php").map{
            "raw/"+it+"?type=stb&action=get_profile&JsHttpRequest=1-xml"},requests.map{it.first})
    }
    @Test fun sessionPipelineKeepsInlineVersusDelayedProfileExceptionBoundary() {
        for(inline in listOf(false,true)) {
            val state=com.rabie.tv2.domain.sources.StalkerSessionState191()
            var retries=0;var profileReply:((String)->Unit)?=null
            val thrown=IllegalStateException("settings dispatch")
            val result=runCatching {state.handshake191("base",0,{_,success,_->success("raw")},{"token"},
                {url,success,_->if(url.contains("action=get_profile")){if(inline)success("profile")else profileReply=success}else throw thrown},
                {fail("finish")},{fail("content")},{delay,_->assertEquals(500L,delay);retries++},{fail("failed")})}
            assertTrue(result.isSuccess)
            if(inline)assertEquals(1,retries)
            else {assertEquals(0,retries);assertSame(thrown,runCatching{profileReply!!("profile")}.exceptionOrNull());assertEquals(0,retries)}
            assertEquals("token",state.token)
        }
    }
    @Test fun reconnectPreparationNullAndHeaderFailuresKeepOriginalCatchAndPartialState() {
        for(mode in 0..4) {
            fun run(actual:Boolean):List<Any?> {
                val state=com.rabie.tv2.domain.sources.StalkerSessionState191();state.token="old-token"
                state.headers=object:LinkedHashMap<String,String>() {
                    override fun put(key:String,value:String):String? {if(mode==3)throw IllegalStateException("header");return super.put(key,value)}
                }
                val events=arrayListOf<String>()
                val prepare={events.add("parse");if(mode==1)throw IllegalStateException("parse")
                    if(mode==0)null else com.rabie.tv2.domain.sources.StalkerPortalEndpoint.Endpoint("new-base",if(mode==2)null else "host","new-mac")}
                val start={base:String,mac:String->events.add("start:$base:$mac:"+state.reconnectOnly);if(mode==4)throw IllegalStateException("start")}
                if(actual)state.reconnect191(true,{true},{events.add("clear")},prepare,start)
                else {try {
                    state.token="";events.add("clear")
                    fun frozen(){val endpoint=prepare()?:return;state.prepareReconnect191(endpoint.base,endpoint.mac,endpoint.host);start(endpoint.base,endpoint.mac)}
                    frozen()
                }catch(e:Exception){state.reconnectOnly=false}}
                return listOf(events,state.token,state.basePath,state.mac,state.cookie,state.reconnectOnly,state.headers.toMap())
            }
            assertEquals(run(false),run(true))
        }
    }
    @Test fun bootstrapPreparationFailureStaysOutsideInvalidLinkCatch() {
        for(nullHost in listOf(false,true)) for(startFails in listOf(false,true)) {
            fun run(actual:Boolean):List<Any?> {
                val state=com.rabie.tv2.domain.sources.StalkerSessionState191();state.reconnectOnly=true
                val events=arrayListOf<String>()
                val endpoint=com.rabie.tv2.domain.sources.StalkerPortalEndpoint.Endpoint("base",if(nullHost)null else "host","mac")
                val connect={base:String,mac:String->events.add("start:$base:$mac");if(startFails)throw IllegalStateException("start")}
                val result=runCatching {
                    if(actual)state.bootstrap191({true},{error("offline")},{events.add("loading")},{events.add("debug")},
                        {endpoint},{events.add("invalid")},connect,{},{})
                    else {state.clearAcceptedEndpoint191();state.resetCatalogueHealth191();events.add("loading");state.clearCredentials191();events.add("debug")
                        state.prepareInitial191(endpoint.base,endpoint.mac,endpoint.host);connect(endpoint.base,endpoint.mac)}
                }
                val error=result.exceptionOrNull()
                return listOf(events,state.basePath,state.mac,state.cookie,state.headers.toMap(),state.reconnectOnly,error?.javaClass?.name,
                    if(error is NullPointerException)null else error?.message)
            }
            assertEquals(run(false),run(true))
        }
    }
    @Test fun bootstrapAndForcedReconnectKeepFrozenPendingCallbackSemantics() {
        for(reverse in listOf(false,true)) for(oldError in listOf(false,true))
        for(replaceHeaders in listOf(false,true)) for(queued in listOf(false,true)) {
            val old=SessionWireScreen191(queued);val now=SessionWireScreen191(queued)
            fun compare() {
                assertEquals(old.snapshot(),now.snapshot())
                fun state(screen:SessionWireScreen191):List<Any> {val s=screen.stalkerSessionState
                    return listOf(s.basePath,s.mac,s.cookie,s.headers.toMap(),s.acceptedApi,s.catalogueHealthy,s.cataloguePartial,s.catalogueComplete)}
                assertEquals(state(old),state(now))
            }
            for(screen in listOf(old,now)) {
                val s=screen.stalkerSessionState;s.acceptedApi="old-api";s.catalogueHealthy=false;s.cataloguePartial=true
                val endpoint=com.rabie.tv2.domain.sources.StalkerPortalEndpoint.Endpoint("initial-base","initial-host","initial-mac")
                val online={screen.events.add("online");true};val loading={screen.events.add("loading");Unit}
                val debug={screen.events.add("debug");Unit};val retire={screen.events.add("retire");Unit};val pages={screen.events.add("pages");Unit}
                if(screen===now)s.bootstrap191(online,{fail("offline")},loading,debug,{endpoint},{fail("invalid")},
                    {base,mac->screen.performHandshake(base,mac,0)},retire,pages)
                else {
                    s.clearAcceptedEndpoint191();retire();s.resetCatalogueHealth191();pages()
                    assertTrue(online());loading();s.clearCredentials191();debug()
                    s.prepareInitial191(endpoint.base,endpoint.mac,endpoint.host)
                    screen.frozenPerformHandshake191(endpoint.base,endpoint.mac,0)
                }
            }
            compare()
            // Force while the first handshake is outstanding, retaining original unguarded callbacks.
            for(screen in listOf(old,now)) {
                val s=screen.stalkerSessionState
                val endpoint=com.rabie.tv2.domain.sources.StalkerPortalEndpoint.Endpoint("renew-base","renew-host","renew-mac")
                val clear={screen.events.add("clear:"+s.token);Unit}
                if(screen===now)s.reconnect191(true,{true},clear,{endpoint},{base,mac->screen.performHandshake(base,mac,0)})
                else {s.token="";clear();s.prepareReconnect191(endpoint.base,endpoint.mac,endpoint.host)
                    screen.frozenPerformHandshake191(endpoint.base,endpoint.mac,0)}
                if(replaceHeaders)s.headers=hashMapOf("Replacement" to "current")
                screen.REQUEST_TAG="renew-tag"
            }
            compare()
            val order=if(reverse)listOf(1,0)else listOf(0,1)
            for(i in order) {
                for(screen in listOf(old,now)) {
                    if(i==0 && oldError)screen.requestQueue[i].error("old-network-error")
                    else screen.requestQueue[i].success("{\"js\":{\"token\":\"reply-$i\"}}")
                }
                compare()
                if(i==0 && oldError) {
                    old.scheduled.removeAt(0)();now.scheduled.removeAt(0)();compare()
                    old.requestQueue.last().success("{\"js\":{\"token\":\"old-retry\"}}")
                    now.requestQueue.last().success("{\"js\":{\"token\":\"old-retry\"}}")
                    compare()
                }
                // Both old and renewed requests deliberately read the current reconnect flag/headers.
                old.requestQueue.last().success("profile");now.requestQueue.last().success("profile");compare()
                old.requestQueue.last().success("settings");now.requestQueue.last().success("settings");compare()
            }
            assertEquals(1,now.events.count{it=="reconnected"})
            assertEquals(1,now.events.count{it.startsWith("content:")})
            assertEquals("renew-base",now.stalkerSessionState.basePath)
            assertEquals("renew-mac",now.stalkerSessionState.mac)
            assertFalse(now.stalkerReconnectOnly)
        }
    }
    @Test fun requestHeaderOwnerReturnsFreshCurrentMapWithCookieReadAfterCopy() {
        val state=com.rabie.tv2.domain.sources.StalkerSessionState191()
        state.headers=hashMapOf("Cookie" to "stale", "Authorization" to "old")
        state.cookie="first"
        val snapshot=state.requestHeaders191()
        assertEquals(mapOf("Cookie" to "first","Authorization" to "old"),snapshot)
        assertNotSame(state.headers,snapshot)
        snapshot["Only-Snapshot"]="local"
        assertFalse(state.headers.containsKey("Only-Snapshot"))
        state.headers=hashMapOf("Replacement" to "new");state.cookie="second"
        assertEquals(mapOf("Replacement" to "new","Cookie" to "second"),state.requestHeaders191())
        assertEquals("first",snapshot["Cookie"])
        // A map can synchronously change the cookie while HashMap copies its entries.
        state.cookie="before-copy"
        state.headers=object:AbstractMutableMap<String,String>() {
            override val entries:MutableSet<MutableMap.MutableEntry<String,String>>
                get(){state.cookie="during-copy";return hashMapOf("Copied" to "yes").entries}
            override fun put(key:String,value:String):String?=error("unexpected write")
        }
        assertEquals(mapOf("Copied" to "yes","Cookie" to "during-copy"),state.requestHeaders191())
        val thrown=IllegalStateException("copy")
        state.headers=object:AbstractMutableMap<String,String>() {
            override val entries:MutableSet<MutableMap.MutableEntry<String,String>> get()=throw thrown
            override fun put(key:String,value:String):String?=error("unexpected write")
        }
        assertSame(thrown,runCatching {state.requestHeaders191()}.exceptionOrNull())
    }
    @Test fun refreshSessionRollbackPreservesAllWritesCurrentHeaderIdentityAndUntouchedState() {
        for(mode in 0..4)for(replace in listOf(false,true))for(fatal in listOf(false,true)) {
            fun run(actual:Boolean):List<Any?> {
                val state=com.rabie.tv2.domain.sources.StalkerSessionState191()
                state.acceptedApi="old-api";state.apiRoot="old-root";state.apiServer="old-server";state.apiMac="old-api-mac"
                state.token="old-token";state.cookie="old-cookie";state.basePath="old-base";state.mac="old-mac"
                state.headers=hashMapOf("Authorization" to "old-auth","Cookie" to "header-cookie")
                val events=mutableListOf<String>()
                fun values():List<Any?> = listOf(state.acceptedApi,state.apiRoot,state.apiServer,state.apiMac,state.token,state.cookie,state.basePath,state.mac)
                val undo=if(actual)state.captureRefreshRollback191()else {
                    val oldApi=state.acceptedApi;val oldApiRoot=state.apiRoot;val oldApiServer=state.apiServer;val oldApiMac=state.apiMac
                    val oldToken=state.token;val oldCookie=state.cookie;val oldBase=state.basePath;val oldMac=state.mac;val oldHeaders=HashMap(state.headers)
                    val work:()->Unit={state.acceptedApi=oldApi;state.apiRoot=oldApiRoot;state.apiServer=oldApiServer;state.apiMac=oldApiMac
                        state.token=oldToken;state.cookie=oldCookie;state.basePath=oldBase;state.mac=oldMac;state.headers.clear();state.headers.putAll(oldHeaders)};work
                }
                val second=hashMapOf("Second" to "untouched")
                state.headers=object:LinkedHashMap<String,String>() {
                    override fun clear(){events.add("clear:"+values());if(mode==1){if(fatal)throw AssertionError("clear")else throw IllegalStateException("clear")}
                        super.clear();if(replace)state.headers=second}
                    override fun putAll(from:Map<out String,String>){events.add("putAll:"+values());if(mode==2){if(fatal)throw AssertionError("putAll")else throw IllegalStateException("putAll")};super.putAll(from)}
                }.apply{put("Current","new")}
                val target=state.headers
                state.acceptedApi="new-api";state.apiRoot="new-root";state.apiServer="new-server";state.apiMac="new-api-mac"
                state.token="new-token";state.cookie="new-cookie";state.basePath="new-base";state.mac="new-mac"
                state.reconnectOnly=true;state.catalogueHealthy=false;state.cataloguePartial=true;state.catalogueComplete=true
                state.pendingContent.set(7);state.maxRetries=9
                if(mode==3)state.headers.clear()
                val result=runCatching {undo();if(mode==4)undo()}
                return listOf(events,values(),state.headers.toMap(),target.toMap(),second.toMap(),state.headers===target,state.headers===second,
                    state.reconnectOnly,state.catalogueHealthy,state.cataloguePartial,state.catalogueComplete,state.pendingContent.get(),state.maxRetries,
                    result.exceptionOrNull()?.javaClass?.name,result.exceptionOrNull()?.message)
            }
            assertEquals(run(false),run(true))
        }
    }
    @Test fun refreshSessionRollbackCapturesFieldsBeforeCopyAndDoesNotExposeCredentials() {
        val state=com.rabie.tv2.domain.sources.StalkerSessionState191()
        state.token="secret-token-191";state.cookie="secret-cookie-191";state.basePath="secret-base-191";state.acceptedApi="accepted-before"
        state.headers=object:AbstractMutableMap<String,String>() {
            override val entries:MutableSet<MutableMap.MutableEntry<String,String>>
                get(){state.token="changed-during-copy";state.basePath="changed-base";state.acceptedApi="changed-api";return hashMapOf("Authorization" to "secret-header-191").entries}
            override fun put(key:String,value:String):String?=error("unexpected put")
        }
        val undo=state.captureRefreshRollback191()
        val text=undo.toString()
        for(secret in listOf("secret-token-191","secret-cookie-191","secret-base-191","secret-header-191"))assertFalse(text.contains(secret))
        val current=hashMapOf("Other" to "new");state.headers=current;undo()
        assertEquals("secret-token-191",state.token);assertEquals("secret-cookie-191",state.cookie);assertEquals("secret-base-191",state.basePath)
        assertEquals("accepted-before",state.acceptedApi);assertSame(current,state.headers)
        assertEquals(mapOf("Authorization" to "secret-header-191"),current)
    }
    @Test fun refreshSessionSnapshotCopyFailureEscapesWithoutCredentialOrFlagReset() {
        for(fatal in listOf(false,true)) {
            val state=com.rabie.tv2.domain.sources.StalkerSessionState191();state.token="keep";state.cookie="keep-cookie";state.reconnectOnly=true
            val thrown:Throwable=if(fatal)AssertionError("copy")else IllegalStateException("copy")
            state.headers=object:AbstractMutableMap<String,String>() {
                override val entries:MutableSet<MutableMap.MutableEntry<String,String>> get()=throw thrown
                override fun put(key:String,value:String):String?=error("unexpected put")
            }
            assertSame(thrown,runCatching{state.captureRefreshRollback191()}.exceptionOrNull())
            assertEquals("keep",state.token);assertEquals("keep-cookie",state.cookie);assertTrue(state.reconnectOnly)
        }
    }
    private class Port : StalkerSessionPort {
        override var maxRetries = 7
        data class Request(val url: String, val timeout: Int, val success: (String) -> Unit, val failure: () -> Unit)
        val requests = arrayListOf<Request>()
        val delayed = arrayListOf<Pair<Long, () -> Unit>>()
        val tokens = arrayListOf<String>()
        val completed = arrayListOf<Pair<String, String>>()
        var failures = 0
        override fun request(url: String, timeoutMillis: Int, success: (String) -> Unit, error: () -> Unit) {
            requests.add(Request(url, timeoutMillis, success, error))
        }
        override fun later(delayMillis: Long, action: () -> Unit) { delayed.add(delayMillis to action) }
        override fun acceptToken(token: String) { tokens.add(token) }
        override fun complete(base: String, mac: String) { completed.add(base to mac) }
        override fun failed() { failures++ }
        fun coordinator() = StalkerSessionCoordinator(this) { StalkerTokenDecoder.read(it) }
        fun retry() { val (delay, action) = delayed.removeAt(0); assertEquals(500L, delay); action() }
    }
    @Test fun handshakeUsesOriginalUrlAndTimeout() {
        val p = Port(); p.coordinator().handshake("http://portal", "mac", 0)
        assertEquals("http://portal/server/load.php?type=stb&action=handshake&token=&JsHttpRequest=1-xml", p.requests.single().url)
        assertEquals(15000, p.requests.single().timeout)
    }
    @Test fun acceptedTokenAdvancesToProfile() {
        val p = Port(); p.coordinator().handshake("h", "m", 0); p.requests.last().success("""{"js":{"token":"token"}}""")
        assertEquals(listOf("token"), p.tokens); assertTrue(p.requests.last().url.contains("action=get_profile"))
        assertEquals(15000, p.requests.last().timeout)
    }
    @Test fun malformedHandshakeRetriesAfter500ms() {
        val p = Port(); p.coordinator().handshake("h", "m", 0); p.requests.last().success("not-json")
        assertEquals(1, p.requests.size); p.retry()
        assertTrue(p.requests.last().url.startsWith("h/stalker_portal/server/load.php?"))
    }
    @Test fun absentAndEmptyTokensRetryWithoutAdvancing() {
        for (response in listOf("{}", "{\"js\":{}}", "{\"js\":\"\"}")) {
            val p = Port(); p.coordinator().handshake("h", "m", 0); p.requests.last().success(response)
            assertEquals(1, p.delayed.size); assertTrue(p.tokens.isEmpty())
        }
    }
    @Test fun networkFailuresCycleAllFiveHandshakePathsBeforeWrapping() {
        val p = Port(); p.coordinator().handshake("h", "m", 0)
        repeat(5) { p.requests.last().failure(); p.retry() }
        val paths = p.requests.map { it.url.substringBefore('?') }
        assertEquals(listOf("h/server/load.php", "h/stalker_portal/server/load.php", "h/portal.php", "h/c/server/load.php", "h/stalker_portal/c/server/load.php", "h/server/load.php"), paths)
    }
    @Test fun maxRetriesStopsDispatchAndNotifiesFailure() {
        val p = Port(); p.coordinator().handshake("h", "m", 7)
        assertTrue(p.requests.isEmpty()); assertEquals(1, p.failures)
    }
    @Test fun finalHandshakeFailureRetriesThenHitsLimit() {
        val p = Port(); p.coordinator().handshake("h", "m", 6); p.requests.last().failure(); p.retry()
        assertEquals(1, p.requests.size); assertEquals(1, p.failures)
    }
    @Test fun profileFailureRetriesSameEndpointThenFailsWithoutFalseCompletion() {
        val p = Port(); p.coordinator().profile("h", "m", 0)
        p.requests.last().failure(); p.retry(); p.requests.last().failure()
        assertEquals(listOf("h/server/load.php", "h/server/load.php"), p.requests.map { it.url.substringBefore('?') })
        assertEquals(1, p.failures); assertTrue(p.completed.isEmpty())
    }
    @Test fun successfulProfileLoadsAccountInfoOnSameEndpoint() {
        val p = Port(); p.coordinator().profile("h", "m", 0); p.requests.last().success("ignored")
        assertTrue(p.requests.last().url.contains("type=account_info&action=get_main_info"))
    }
    @Test fun settingsSuccessAndFailureBothCompleteOriginalContext() {
        for (success in listOf(true, false)) {
            val p = Port(); p.coordinator().settings("h", "m")
            if (success) p.requests.single().success("ignored") else p.requests.single().failure()
            assertEquals(listOf("h" to "m"), p.completed)
        }
    }
    @Test fun tokenDecoderRetainsShapeAndPrecedence() {
        assertEquals("t", StalkerTokenDecoder.read("""{"js":{"token":"t","random":"r"}}"""))
        assertEquals("r", StalkerTokenDecoder.read("""{"js":{"random":"r"}}"""))
        assertEquals("s", StalkerTokenDecoder.read("""{"js":"s"}"""))
        assertNull(StalkerTokenDecoder.read("{}"))
    }
    @Test fun normalSequenceCompletesWithoutAnyRetry() {
        val p = Port(); p.coordinator().handshake("h", "m", 0)
        p.requests.last().success("""{"js":"token"}"""); p.requests.last().success("profile"); p.requests.last().success("settings")
        assertEquals(3, p.requests.size); assertTrue(p.delayed.isEmpty())
        assertEquals(listOf("h" to "m"), p.completed)
    }
}

internal class FrozenSessionFields191 {
internal var stalkerToken: String =     ""
internal var stalkerCookie =     ""
internal var stalkerHeaders: MutableMap<String, String> = HashMap<String, String>()
internal var stalkerBasePath: String =     ""
internal var stalkerMac =     ""
internal var stalkerReconnectOnly: Boolean = false

    fun snapshot(): List<Any> = listOf(stalkerToken,stalkerCookie,stalkerHeaders.toMap(),stalkerBasePath,stalkerMac,stalkerReconnectOnly)
}

internal class GroupedSessionFields191 {
internal val stalkerSessionState = com.rabie.tv2.domain.sources.StalkerSessionState191()
internal var stalkerToken: String
    get() = stalkerSessionState.token
    set(value) { stalkerSessionState.token = value }
internal var stalkerCookie: String
    get() = stalkerSessionState.cookie
    set(value) { stalkerSessionState.cookie = value }
internal var stalkerHeaders: MutableMap<String, String>
    get() = stalkerSessionState.headers
    set(value) { stalkerSessionState.headers = value }
internal var stalkerBasePath: String
    get() = stalkerSessionState.basePath
    set(value) { stalkerSessionState.basePath = value }
internal var stalkerMac: String
    get() = stalkerSessionState.mac
    set(value) { stalkerSessionState.mac = value }
internal var stalkerReconnectOnly: Boolean
    get() = stalkerSessionState.reconnectOnly
    set(value) { stalkerSessionState.reconnectOnly = value }

    fun snapshot(): List<Any> = listOf(stalkerToken,stalkerCookie,stalkerHeaders.toMap(),stalkerBasePath,stalkerMac,stalkerReconnectOnly)

    init { stalkerSessionState.maxRetries=6 }
    var MAX_RETRIES=6;var failoverSilent=false
    fun runOnUiThread(work:Runnable) {work.run()}
    fun showLoading(visible:Boolean) {events.add("loading:"+visible)}
    fun notice191() {events.add("notice")}
    fun failoverNext(message:String) {events.add("failover:"+message)}
    val events=mutableListOf<String>();val delayed=mutableListOf<()->Unit>()
    var failureMode=0
    val handler=object:SessionDelay191 {
        override fun postDelayed(action:()->Unit,delay:Long) {
            events.add("later:"+delay)
            if(failureMode==3) throw IllegalStateException("schedule")
            delayed.add(action)
        }
    }
    fun fetchStalkerProfile(base:String,mac:String,attempt:Int) {
        events.add("profile:$base:$mac:$attempt")
        if(failureMode==2) throw IllegalStateException("profile")
    }
    fun performHandshake(base:String,mac:String,attempt:Int) {events.add("retry:$base:$mac:$attempt")}
}

internal interface SessionDelay191 {fun postDelayed(action:()->Unit,delay:Long)}
internal fun GroupedSessionFields191.actualHandshakeReply191(response: String, base: String, mac: String, attempt: Int) {
    stalkerSessionState.handshake191(
        base, attempt,
        request = { url, success, error -> success(response) },
        readToken = { response -> com.rabie.tv2.data.sources.stalker.StalkerTokenDecoder.read(response) },
        requestSession = { _, _, _ -> fetchStalkerProfile(base, mac, 0) },
        finishReconnect = { error("listener boundary") }, content = { error("listener boundary") },
        later = { delay, _ -> handler.postDelayed({ performHandshake(base, mac, attempt + 1) }, delay) },
        failed = { runOnUiThread({ ->  showLoading(false); if (!failoverSilent) notice191(); failoverNext("فشل الاتصال بالسيرفر"); }) }
    )
}
private fun GroupedSessionFields191.frozenHandshakeReply191(response:String,base:String,mac:String,attempt:Int) {  try { var obj: org.json.JSONObject = org.json.JSONObject(response); if (obj.has(      "js"      )) { var js: Any = obj.get(      "js"      ); var token: String? = null; if (js is org.json.JSONObject) { var jsObj: org.json.JSONObject = js as org.json.JSONObject; if (jsObj.has(      "token"      )) token = jsObj.getString(      "token"      ); else if (jsObj.has(      "random"      )) token = jsObj.getString(      "random"      ); } else if (js is String) token = js as String; if (token != null && !token!!.isEmpty()) { stalkerToken = token; stalkerHeaders.put(      "Authorization"      ,       "Bearer "       + token); fetchStalkerProfile(base, mac, 0); } else handler.postDelayed({ ->  performHandshake(base, mac, attempt + 1) }, 500); } else handler.postDelayed({ ->  performHandshake(base, mac, attempt + 1) }, 500); } catch (e: Exception) { handler.postDelayed({ ->  performHandshake(base, mac, attempt + 1) }, 500); }  }

private fun frozenHandshakeToken191(response: String): String? { var obj: org.json.JSONObject = org.json.JSONObject(response); if (obj.has(      "js"      )) { var js: Any = obj.get(      "js"      ); var token: String? = null; if (js is org.json.JSONObject) { var jsObj: org.json.JSONObject = js as org.json.JSONObject; if (jsObj.has(      "token"      )) token = jsObj.getString(      "token"      ); else if (jsObj.has(      "random"      )) token = jsObj.getString(      "random"      ); } else if (js is String) token = js as String; return token; }; return null; }

internal fun SessionWireScreen191.performHandshake(base: String, mac: String, attempt: Int) {
    stalkerSessionState.handshake191(
        base, attempt,
        request = { url, success, error -> legacyStalkerText191(5000).get(url, success) { error() } },
        readToken = { response -> com.rabie.tv2.data.sources.stalker.StalkerTokenDecoder.read(response) },
        requestSession = { url, success, error -> legacyStalkerText191().get(url, success) { error() } },
        finishReconnect = { finishStalkerReconnect() },
        content = { fetchStalkerContent(base, mac) },
        later = { delay, action -> handler.postDelayed({ action() }, delay) },
        failed = { runOnUiThread({ ->  showLoading(false); if (!failoverSilent) notice191(); failoverNext("فشل الاتصال بالسيرفر"); }) }
    )
}
internal fun SessionWireScreen191.frozenPerformHandshake191(base: String, mac: String, attempt: Int) { if (attempt >= MAX_RETRIES) { runOnUiThread({ ->  showLoading(false); if (!failoverSilent) notice191(); failoverNext("فشل الاتصال بالسيرفر"); }); return; }; var paths: MutableList<String>? = arrayListOf(      "/server/load.php"      ,       "/stalker_portal/server/load.php"      ,       "/portal.php"      ,       "/c/server/load.php"      ,       "/stalker_portal/c/server/load.php"      ); var handshakeUrl: String = base + paths!![attempt % paths!!.size] +       "?type=stb&action=handshake&token=&JsHttpRequest=1-xml"      ; RecordedSessionText191(requestQueue, REQUEST_TAG, 5000, headers@{ var h: MutableMap<String, String> = HashMap(stalkerHeaders); h.put(      "Cookie"      , stalkerCookie); return@headers h; }).get(handshakeUrl, Listener@{ response ->  try { var token: String? = com.rabie.tv2.data.sources.stalker.StalkerTokenDecoder.read(response); if (token != null && !token!!.isEmpty()) { stalkerSessionState.acceptToken191(token); frozenFetchProfile191(base, mac, 0); } else handler.postDelayed({ ->  frozenPerformHandshake191(base, mac, attempt + 1) }, 500); } catch (e: Exception) { handler.postDelayed({ ->  frozenPerformHandshake191(base, mac, attempt + 1) }, 500); } }, ErrorListener@{ error ->  handler.postDelayed({ ->  frozenPerformHandshake191(base, mac, attempt + 1) }, 500) }) }

internal fun SessionWireScreen191.fetchStalkerProfile(base: String, mac: String, attempt: Int) {
    stalkerSessionState.profile191(
        base, attempt,
        request = { url, success, error -> legacyStalkerText191().get(url, success) { error() } },
        settings = { fetchStalkerSettings(base, mac) }
    )
}
internal fun SessionWireScreen191.frozenFetchProfile191(base: String, mac: String, attempt: Int) { var paths: MutableList<String>? = arrayListOf(      "/server/load.php"      ,       "/stalker_portal/server/load.php"      ,       "/portal.php"      ); var profileUrl: String = base + paths!![attempt % paths!!.size] +       "?type=stb&action=get_profile&JsHttpRequest=1-xml"      ; RecordedSessionText191(requestQueue, REQUEST_TAG, 300000, headers@{ var h: MutableMap<String, String> = HashMap(stalkerHeaders); h.put(      "Cookie"      , stalkerCookie); return@headers h; }).get(profileUrl, Listener@{ response ->  frozenFetchSettings191(base, mac) }, ErrorListener@{ error ->  if (attempt < paths!!.size - 1) frozenFetchProfile191(base, mac, attempt + 1); else frozenFetchSettings191(base, mac); }) }

internal fun SessionWireScreen191.fetchStalkerSettings(base: String, mac: String) {
    stalkerSessionState.settings191(
        base,
        request = { url, success, error -> legacyStalkerText191().get(url, success) { error() } },
        finishReconnect = { finishStalkerReconnect() },
        content = { fetchStalkerContent(base, mac) }
    )
}
internal fun SessionWireScreen191.frozenFetchSettings191(base: String, mac: String) { var settingsUrl: String = base +       "/server/load.php?type=stb&action=get_settings&JsHttpRequest=1-xml"      ; RecordedSessionText191(requestQueue, REQUEST_TAG, 300000, headers@{ var h: MutableMap<String, String> = HashMap(stalkerHeaders); h.put(      "Cookie"      , stalkerCookie); return@headers h; }).get(settingsUrl, Listener@{ response ->  if (stalkerReconnectOnly) { stalkerReconnectOnly = false; finishStalkerReconnect(); return@Listener; }; fetchStalkerContent(base, mac); }, ErrorListener@{ error ->  if (stalkerReconnectOnly) { stalkerReconnectOnly = false; finishStalkerReconnect(); return@ErrorListener; }; fetchStalkerContent(base, mac); }) }

internal fun SessionWireScreen191.legacyStalkerText191(timeoutMillis: Int = 300000): com.rabie.tv2.domain.sources.TextRequestTransport =
    RecordedSessionText191(
        requestQueue, REQUEST_TAG, timeoutMillis,
        headers = { stalkerSessionState.requestHeaders191() }
    )

internal class SessionWireScreen191(val queueUi:Boolean) {
    val stalkerSessionState=com.rabie.tv2.domain.sources.StalkerSessionState191()
    val stalkerHeaders get()=stalkerSessionState.headers
    var stalkerCookie:String get()=stalkerSessionState.cookie
        set(value){stalkerSessionState.cookie=value}
    var stalkerReconnectOnly:Boolean get()=stalkerSessionState.reconnectOnly
        set(value){stalkerSessionState.reconnectOnly=value}
    init { stalkerSessionState.maxRetries=6 }
    var MAX_RETRIES=6;var failoverSilent=false;var REQUEST_TAG:Any="initial-tag"
    val requestQueue=mutableListOf<RecordedSessionRequest191>()
    val events=mutableListOf<String>();val scheduled=mutableListOf<()->Unit>();val ui=mutableListOf<Runnable>()
    val handler=object:SessionDelay191 {
        override fun postDelayed(action:()->Unit,delay:Long){events.add("later:"+delay);scheduled.add(action)}
    }
    fun runOnUiThread(work:Runnable){events.add("ui");if(queueUi)ui.add(work) else work.run()}
    fun showLoading(visible:Boolean){events.add("loading:"+visible)}
    fun notice191(){events.add("notice")}
    fun failoverNext(message:String){events.add("failover:"+message)}
    fun finishStalkerReconnect(){events.add("reconnected")}
    fun fetchStalkerContent(base:String,mac:String){events.add("content:$base:$mac")}
    fun snapshot():List<Any> = listOf(events.toList(),requestQueue.map {it.snapshot()},
        scheduled.size,ui.size,stalkerSessionState.token,stalkerReconnectOnly)
}
internal class RecordedSessionRequest191(val url:String,val tag:Any,val timeout:Int,
    val headers:()->Map<String,String>,val success:(String)->Unit,val error:(String?)->Unit) {
    fun snapshot():List<Any> = listOf(url,tag,timeout,headers())
}
internal class RecordedSessionText191(val queue:MutableList<RecordedSessionRequest191>,val tag:Any,
    val timeout:Int,val headers:()->Map<String,String>):com.rabie.tv2.domain.sources.TextRequestTransport {
    override fun get(url:String,onSuccess:(String)->Unit,onError:(String?)->Unit) {
        queue.add(RecordedSessionRequest191(url,tag,timeout,headers,onSuccess,onError))
    }
}

/** Platform URI seam shared by both preserved191 endpoint policies. */
private fun adaptedPlatformAddress191(input: String, parse: (String) -> com.rabie.tv2.domain.sources.StalkerPortalEndpoint.Address): com.rabie.tv2.domain.sources.StalkerPortalEndpoint.Address {
    val uri = parse(input)
    return object : com.rabie.tv2.domain.sources.StalkerPortalEndpoint.Address {
        override val host: String? get() = uri.host
        override val port: Int get() = uri.port
        override val scheme: String? get() = uri.scheme
        override val path: String? get() = uri.path
        override fun queryParameter(name: String): String? = uri.queryParameter(name)
    }
}

internal class SourceStateScreen191 {
var activeServerId=""
var stalkerBasePath:String get()=stalkerSessionState.basePath
    set(value){stalkerSessionState.basePath=value}
var stalkerMac:String get()=stalkerSessionState.mac
    set(value){stalkerSessionState.mac=value}
internal val stalkerSessionState = com.rabie.tv2.domain.sources.StalkerSessionState191()
internal var stalkerAcceptedApi: String
    get() = stalkerSessionState.acceptedApi
    set(value) { stalkerSessionState.acceptedApi = value }
internal var stalkerApiServer: String
    get() = stalkerSessionState.apiServer
    set(value) { stalkerSessionState.apiServer = value }
internal var stalkerApiRoot: String
    get() = stalkerSessionState.apiRoot
    set(value) { stalkerSessionState.apiRoot = value }
internal var stalkerApiMac: String
    get() = stalkerSessionState.apiMac
    set(value) { stalkerSessionState.apiMac = value }
internal var stalkerCatalogueHealthy9: Boolean
    get() = stalkerSessionState.catalogueHealthy
    set(value) { stalkerSessionState.catalogueHealthy = value }
internal var stalkerCatalogueComplete9: Boolean
    get() = stalkerSessionState.catalogueComplete
    set(value) { stalkerSessionState.catalogueComplete = value }
internal var stalkerCataloguePartial185: Boolean
    get() = stalkerSessionState.cataloguePartial
    set(value) { stalkerSessionState.cataloguePartial = value }
}

internal fun SourceStateScreen191.stalkerApi9(base: String? = stalkerBasePath): String =
    stalkerSessionState.api191(base) { activeServerId }
internal fun SourceStateScreen191.frozenApi191(base: String? = stalkerBasePath): String =
    if (stalkerApiServer == activeServerId && stalkerApiRoot == base && stalkerApiMac == stalkerMac && stalkerAcceptedApi.isNotEmpty())
        stalkerAcceptedApi else com.rabie.tv2.domain.sources.StalkerApiUrl.endpoint(base)
