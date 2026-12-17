package com.rabie.tv2.domain.account

/** Shared legacy date policy; intentionally preserves permissive malformed-date handling. */
object SubscriptionExpiry191 {
fun active(expiry: String, nowMillis: Long = System.currentTimeMillis()): Boolean {
try {
if (expiry == null || expiry.trim().isEmpty()) return true;
var s: String = expiry.trim().replace(      "."      ,       "-"      ).replace(      "/"      ,       "-"      ).replace(      " "      ,       ""      )
var p: Array<String> = s.split("-").toTypedArray()
if (p.size != 3) return true;
var a: Int = Integer.parseInt(p[0]); var b: Int = Integer.parseInt(p[1]); var c: Int = Integer.parseInt(p[2])
var year: Int = 0
var month: Int = 0
var day: Int = 0
if (p[0].length == 4 || a > 31) { year = a; month = b; day = c; }
else { day = a; month = b; year = c; }
if (month < 1 || month > 12 || day < 1 || day > 31 || year < 2000 || year > 2100) return true;
var exp = java.util.Calendar.getInstance()
exp.clear();
exp.set(year, month - 1, day, 23, 59, 59);
return nowMillis <= exp.getTimeInMillis();
} catch (e: Exception) { return true; }
}

}
