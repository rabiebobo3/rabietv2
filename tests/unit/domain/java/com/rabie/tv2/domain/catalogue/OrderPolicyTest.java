package com.rabie.tv2.domain.catalogue;
import org.junit.Test;
import java.util.*;
import static org.junit.Assert.*;
public class OrderPolicyTest {
 private List<String> l(String... a){return Arrays.asList(a);}
 @Test public void literalLegacyDelimiter(){assertEquals(l("القسم الثاني","القسم الأول"),OrderPolicy.legacy("القسم الثاني|||القسم الأول"));}
 @Test public void singleLegacyValue(){assertEquals(l("beIN"),OrderPolicy.legacy("beIN"));}
 @Test public void emptyLegacy(){assertTrue(OrderPolicy.legacy("").isEmpty());assertTrue(OrderPolicy.legacy(null).isEmpty());}
 @Test public void neverSplitSinglePipeInName(){assertEquals(l("FR | SPORT","AR"),OrderPolicy.legacy("FR | SPORT|||AR"));}
 @Test public void newGroupsAppended(){assertEquals(l("B","A","C"),OrderPolicy.apply(l("A","B","C"),l("B","A")));}
 @Test public void missingGroupsIgnoredNotInvented(){assertEquals(l("B","A"),OrderPolicy.apply(l("A","B"),l("removed","B","A")));}
 @Test public void serverRefreshDifferentOrderPreservesCustom(){assertEquals(l("3","1","2","4"),OrderPolicy.apply(l("1","4","2","3"),l("3","1","2")));}
 @Test public void noOrderPreservesServerOrder(){assertEquals(l("C","A","B"),OrderPolicy.apply(l("C","A","B"),l()));}
 @Test public void temporarilyMissingEntriesNotLostOnExplicitSave(){assertEquals(l("B","A","hidden"),OrderPolicy.retainMissing(l("B","A"),l("hidden","A","B")));}
 @Test public void trailingEmptyDuplicatesCleaned(){assertEquals(l("A","B"),OrderPolicy.legacy("A|||A|||B|||"));}
 @Test public void identifiersPreserved(){assertEquals("123",OrderPolicy.itemKey("123","name"));}
 @Test public void emptyIdNameFallback(){assertEquals("name:قناة",OrderPolicy.itemKey("","قناة"));}
 @Test public void manyChannelsOrderedEfficiently(){List<String>a=new ArrayList<>(),b=new ArrayList<>();for(int i=0;i<10000;i++)a.add(""+i);b.addAll(a);Collections.reverse(b);assertEquals(b,OrderPolicy.apply(a,b));}
 @Test public void restoreOrderAfterSecondLoad(){List<String>saved=OrderPolicy.legacy("z|||a|||b");List<String>first=OrderPolicy.apply(l("a","b","z"),saved);assertEquals(first,OrderPolicy.apply(l("b","z","a"),saved));}
}
