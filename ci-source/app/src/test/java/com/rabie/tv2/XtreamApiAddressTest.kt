package com.rabie.tv2

import com.rabie.tv2.domain.sources.XtreamApiAddress;
import org.junit.Assert.*;
import org.junit.Test;

class XtreamApiAddressTest {
    private val builder = XtreamApiAddress { "encoded($it)" }
    @Test fun credentialValuesUseInjectedEncoder() {
        assertEquals("http://host/player_api.php?username=encoded(user)&password=encoded(pass)", builder.build("http://host", "user", "pass", null, null))
    }
    @Test fun actionIsAppendedAsBeforeWithoutEncoding() {
        assertTrue(builder.build("h", "u", "p", "get_live_streams", null).endsWith("&action=get_live_streams"))
    }
    @Test fun nullAndEmptyActionProduceSameAddress() {
        assertEquals(builder.build("h", "u", "p", null, null), builder.build("h", "u", "p", "", null))
    }
    @Test fun parameterOrderAndValuesAreRetained() {
        assertTrue(builder.build("h", "u", "p", "a", linkedMapOf("category_id" to "1", "name" to "عربي & x"))
            .endsWith("&action=a&category_id=encoded(1)&name=encoded(عربي & x)"))
    }
    @Test fun emptyParameterValuesRemainOmitted() {
        assertFalse(builder.build("h", "u", "p", null, linkedMapOf("empty" to "")).contains("&empty="))
    }
    @Test fun hostIsNotSilentlyRenormalizedHere() {
        assertTrue(builder.build("http://host/", "u", "p", null, null).startsWith("http://host//player_api.php?"))
    }
    @Test fun emptyCredentialsStillPassThroughEncoder() {
        assertEquals("h/player_api.php?username=encoded()&password=encoded()", builder.build("h", "", "", null, null))
    }
    @Test fun onlyValuesAreEncodedInLegacyParameterFormat() {
        assertTrue(builder.build("h", "u", "p", null, linkedMapOf("series_id" to "42")).endsWith("&series_id=encoded(42)"))
    }
    @Test fun nullParameterValuesRemainOmittedLikeLegacyJavaInterop() {
        assertFalse(builder.build("h", "u", "p", null, linkedMapOf("missing" to null)).contains("&missing="))
    }
}
