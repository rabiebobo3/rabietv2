package com.rabie.tv2;
import org.junit.Test;
import java.util.*;
import static org.junit.Assert.*;
public class OrderPolicy156Test {
 private List<String> l(String... a){return Arrays.asList(a);}
 @Test public void literalLegacyDelimiter(){assertEquals(l("القسم الثاني","القسم الأول"),OrderPolicy156.legacy("القسم الثاني|||القسم الأول"));}
 @Test public void singleLegacyValue(){assertEquals(l("beIN"),OrderPolicy156.legacy("beIN"));}
 @Test public void emptyLegacy(){assertTrue(OrderPolicy156.legacy("").isEmpty());assertTrue(OrderPolicy156.legacy(null).isEmpty());}
 @Test public void neverSplitSinglePipeInName(){assertEquals(l("FR | SPORT","AR"),OrderPolicy156.legacy("FR | SPORT|||AR"));}
 @Test public void newGroupsAppended(){assertEquals(l("B","A","C"),OrderPolicy156.apply(l("A","B","C"),l("B","A")));}
 @Test public void missingGroupsIgnoredNotInvented(){assertEquals(l("B","A"),OrderPolicy156.apply(l("A","B"),l("removed","B","A")));}
 @Test public void serverRefreshDifferentOrderPreservesCustom(){assertEquals(l("3","1","2","4"),OrderPolicy156.apply(l("1","4","2","3"),l("3","1","2")));}
 @Test public void noOrderPreservesServerOrder(){assertEquals(l("C","A","B"),OrderPolicy156.apply(l("C","A","B"),l()));}
 @Test public void temporarilyMissingEntriesNotLostOnExplicitSave(){assertEquals(l("B","A","hidden"),OrderPolicy156.retainMissing(l("B","A"),l("hidden","A","B")));}
 @Test public void trailingEmptyDuplicatesCleaned(){assertEquals(l("A","B"),OrderPolicy156.legacy("A|||A|||B|||"));}
 @Test public void identifiersPreserved(){assertEquals("123",OrderPolicy156.itemKey("123","name"));}
 @Test public void emptyIdNameFallback(){assertEquals("name:قناة",OrderPolicy156.itemKey("","قناة"));}
 @Test public void manyChannelsOrderedEfficiently(){List<String>a=new ArrayList<>(),b=new ArrayList<>();for(int i=0;i<10000;i++)a.add(""+i);b.addAll(a);Collections.reverse(b);assertEquals(b,OrderPolicy156.apply(a,b));}
 @Test public void restoreOrderAfterSecondLoad(){List<String>saved=OrderPolicy156.legacy("z|||a|||b");List<String>first=OrderPolicy156.apply(l("a","b","z"),saved);assertEquals(first,OrderPolicy156.apply(l("b","z","a"),saved));}
}
