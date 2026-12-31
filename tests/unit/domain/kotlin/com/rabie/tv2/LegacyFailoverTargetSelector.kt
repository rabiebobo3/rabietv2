package com.rabie.tv2

import com.rabie.tv2.domain.model.ServerRecord;
import com.rabie.tv2.domain.failover.FailoverTargetSelector.Port;
import com.rabie.tv2.domain.failover.FailoverTargetSelector

/** Frozen original selection prefix. Return-value seam exposes the selected target only. */
class LegacyFailoverTargetSelector(private val port:Port<ServerRecord>) {
 fun select(idx:Int,label:String):ServerRecord? {
if (port.busy || idx < 0 || idx >= port.servers.size) return null;
var target: ServerRecord = port.servers.get(idx)
port.silent = true;
// تحصين: السيرفر يجب أن يكون له عنوان حقيقي (رابط أو بوابة أو ملف) — وإلا اقفز للتالي
var tHost: String = (if (target.url != null) target.url.trim() else "")
var tMac: String = (if (target.mac != null) target.mac.trim() else "")
var tFile: String = (if (target.filePath != null) target.filePath.trim() else "")
if (tHost.isEmpty() && tMac.isEmpty() && tFile.isEmpty()) {

var nxt: Int = idx + 1
if (nxt >= port.servers.size) { port.exhausted(); return null; }
port.retry(nxt, label); return null;
}
if (target.id.equals(port.activeId)) return null;
return target
 }
}
