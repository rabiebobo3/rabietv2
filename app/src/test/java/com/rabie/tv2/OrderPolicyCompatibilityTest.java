package com.rabie.tv2;

import com.rabie.tv2.domain.catalogue.OrderPolicy;
import java.util.*;
import org.junit.Test;
import static org.junit.Assert.*;
import com.rabie.tv2.compat.catalogue.OrderPolicy156;
import com.rabie.tv2.features.main.runtime.*;

/** Explicitly validates the retained legacy facade, separately from domain algorithm tests. */
public class OrderPolicyCompatibilityTest {
 @Test public void legacyAndUniqueDelegateWithoutSchemaChanges() {
  assertEquals(OrderPolicy.legacy("a|||b|||a"),OrderPolicy156.legacy("a|||b|||a"));
  assertEquals(OrderPolicy.unique(Arrays.asList("a",null,"","a","b")),OrderPolicy156.unique(Arrays.asList("a",null,"","a","b")));
 }
 @Test public void applyKeepsAvailableAndSavedInputsUntouched() {
  List<String> available=new ArrayList<>(Arrays.asList("a","b","c"));
  List<String> saved=new ArrayList<>(Arrays.asList("c","a","missing"));
  assertEquals(OrderPolicy.apply(available,saved),OrderPolicy156.apply(available,saved));
  assertEquals(Arrays.asList("a","b","c"),available); assertEquals(Arrays.asList("c","a","missing"),saved);
 }
 @Test public void retainMissingPreservesHiddenEntries() {
  assertEquals(OrderPolicy.retainMissing(Arrays.asList("b","a"),Arrays.asList("hidden","a")),
   OrderPolicy156.retainMissing(Arrays.asList("b","a"),Arrays.asList("hidden","a")));
 }
 @Test public void itemIdentityAndNullFallbackMatchDomain() {
  for(String id:new String[]{null,"","42"}) for(String name:new String[]{null,"","قناة"})
   assertEquals(OrderPolicy.itemKey(id,name),OrderPolicy156.itemKey(id,name));
 }
 @Test public void outputsRemainMutableAndIndependent() {
  List<String> first=OrderPolicy156.legacy("a|||b"); first.add("c");
  assertEquals(Arrays.asList("a","b"),OrderPolicy156.legacy("a|||b"));
 }
}
