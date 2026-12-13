package com.rabie.tv2.compat.catalogue;
import com.android.volley.Response;
import com.rabie.tv2.data.sources.CatalogueStringRequest;
/** Retains legacy binary/source identity; dispatcher implementation belongs to data. */
public class CatalogueStringRequest135 extends CatalogueStringRequest {
 public CatalogueStringRequest135(int method,String url,Response.Listener<String> listener,Response.ErrorListener errorListener) {
  super(method,url,listener,errorListener);
 }
}
