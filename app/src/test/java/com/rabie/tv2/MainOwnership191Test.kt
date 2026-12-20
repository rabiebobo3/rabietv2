package com.rabie.tv2
import com.rabie.tv2.features.playback.session.MainNovaSession191
import com.rabie.tv2.presentation.screen.MainViewBindings191

import org.junit.Assert.*;
import org.junit.Test;
import com.rabie.tv2.features.login.*
import com.rabie.tv2.features.main.runtime.*

class MainOwnership191Test {
 @Test fun viewBindingsBeginUninitializedAndKeepLateinitExceptions() {
  val views=MainViewBindings191()
  val readiness=views.javaClass.declaredMethods.filter { it.name.startsWith("getReady_") }
  assertEquals(45,readiness.size) // 44 view bindings plus the extracted full-side adapter.
  assertTrue(readiness.any { it.name == "getReady_fullSideAdapter" })
  for(check in readiness) {
   assertEquals(false,check.invoke(views))
   val field=check.name.removePrefix("getReady_")
   val getter=views.javaClass.declaredMethods.single { it.name=="get"+field.replaceFirstChar{it.uppercaseChar()} }
   try { getter.invoke(views);fail("Expected uninitialized binding: $field") }
   catch(e:java.lang.reflect.InvocationTargetException) { assertTrue(e.cause is UninitializedPropertyAccessException) }
  }
 }
 @Test fun novaSessionsDoNotShareMutableQueuesOrChannelState() {
  val a=MainNovaSession191();val b=MainNovaSession191()
  assertFalse(a.novaOn9);assertEquals(-1,a.novaPend9);assertEquals(-1L,a.novaPosVal9)
  assertEquals(0,a.novaSeq9);assertNull(a.novaCh9);assertNull(a.novaPendPlayer9)
  a.novaQ9.add("first");a.novaOn9=true;a.novaSeq9=8
  assertTrue(b.novaQ9.isEmpty());assertFalse(b.novaOn9);assertEquals(0,b.novaSeq9)
  assertNotSame(a.novaShadowQ9,b.novaShadowQ9);assertNotSame(a.novaXQ9,b.novaXQ9)
 }
}
