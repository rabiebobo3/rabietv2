package com.rabie.tv2.compat.catalogue;
import java.util.List;
import com.rabie.tv2.domain.catalogue.OrderPolicy;
import com.rabie.tv2.core.storage.*;
/** Compatibility facade only. Ordering implementation belongs to domain. */
public final class OrderPolicy156 {
 private OrderPolicy156() {}
 public static List<String> legacy(String text) { return OrderPolicy.legacy(text); }
 public static List<String> unique(List<String> values) { return OrderPolicy.unique(values); }
 public static List<String> apply(List<String> available,List<String> saved) { return OrderPolicy.apply(available,saved); }
 public static List<String> retainMissing(List<String> visible,List<String> previous) { return OrderPolicy.retainMissing(visible,previous); }
 public static String itemKey(String id,String name) { return OrderPolicy.itemKey(id,name); }
}
