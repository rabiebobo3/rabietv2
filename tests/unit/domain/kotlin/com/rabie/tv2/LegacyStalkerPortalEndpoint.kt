package com.rabie.tv2

import com.rabie.tv2.domain.sources.StalkerPortalEndpoint.Address;
import com.rabie.tv2.domain.sources.StalkerPortalEndpoint.Endpoint;
import com.rabie.tv2.domain.sources.*
import com.rabie.tv2.domain.sources.StalkerPortalEndpoint
/** Frozen original try-body with Android parsing supplied as a test seam. */
object LegacyStalkerPortalEndpoint {
 fun prepare(portalUrl:String,parse:(String)->Address):Endpoint {
 var host:String?=null; var base:String?=null; var mac:String?=null
var uri: Address = parse(portalUrl); host = uri.host; if (uri.port != -1) host +=       ":"       + uri.port; base = uri.scheme +       "://"       + host; var path: String? = uri.path; if (path != null && !path!!.isEmpty() && !path!!.equals(      "/"      )) { var cleanPath: String? = path; if (cleanPath!!.endsWith(      "/"      )) cleanPath = cleanPath!!.substring(0, cleanPath!!.length - 1); if (cleanPath!!.endsWith(      "/c"      )) cleanPath = cleanPath!!.substring(0, cleanPath!!.length - 2); if (cleanPath!!.endsWith(      "/c/"      )) cleanPath = cleanPath!!.substring(0, cleanPath!!.length - 3); base += cleanPath; }; mac = uri.queryParameter(      "mac"      ); if (mac == null || mac.isEmpty()) { var parts: List<String> = path!!.split(      "/"      ); for (part in parts) if (part.matches(Regex("^([0-9A-Fa-f]{2}[:-]){5}([0-9A-Fa-f]{2})$"))) { mac = part; break; } }; if (mac == null || mac.isEmpty()) throw Exception(      "⚠️ عنوان MAC غير موجود"      ); mac = mac.toUpperCase(); var macClean: String = mac.replace(Regex(      "[^0-9A-F]"      ),     ""      ); if (macClean.length != 12) throw Exception(      "⚠️ عنوان MAC غير صالح"      ); mac = macClean.replace(Regex(      "(.{2})(?!$)"      ),     "$1:"      ); return Endpoint(base!!,host,mac!!)
 }
}
