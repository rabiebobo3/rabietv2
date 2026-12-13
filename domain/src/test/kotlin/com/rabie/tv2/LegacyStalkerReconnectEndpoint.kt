package com.rabie.tv2

import com.rabie.tv2.domain.sources.StalkerReconnectEndpoint.Address;
import com.rabie.tv2.domain.sources.StalkerReconnectEndpoint.Endpoint;
import com.rabie.tv2.domain.sources.StalkerReconnectEndpoint
/** Frozen original normalization segment; platform parse supplied by tests. */
object LegacyStalkerReconnectEndpoint {
 fun prepare(url:String,storedMac:String?,parse:(String)->Address):Endpoint? {
var u: String = url; var qi: Int = u.indexOf(      '?'      ); if (qi >= 0) u = u.substring(0, qi); var mac: String = (if (storedMac == null)     ""     else storedMac.trim().toUpperCase()); var uri: Address = parse(u); var host: String? = uri.host; if (host == null) return null; if (uri.port != -1) host +=       ":"       + uri.port; var base: String = uri.scheme +       "://"       + host; var path: String? = uri.path; if (path != null && !path!!.isEmpty() && !path!!.equals(      "/"      )) { var cleanPath: String? = path; if (cleanPath!!.endsWith(      "/"      )) cleanPath = cleanPath!!.substring(0, cleanPath!!.length - 1); if (cleanPath!!.endsWith(      "/c"      )) cleanPath = cleanPath!!.substring(0, cleanPath!!.length - 2); if (cleanPath!!.endsWith(      "/c/"      )) cleanPath = cleanPath!!.substring(0, cleanPath!!.length - 3); base += cleanPath; }; var macClean: String = mac.replace(Regex(      "[^0-9A-F]"      ),     ""      ); if (macClean.length != 12) return null; mac = macClean.replace(Regex(      "(.{2})(?!$)"      ),     "$1:"      ); return Endpoint(base,host!!,mac)
 }
}
