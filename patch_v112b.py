# -*- coding: utf-8 -*-
import sys
M = '/home/user/RabieTV2-Source/app/src/main/java/com/rabie/tv2/MainActivity.kt'
t = open(M, encoding='utf-8').read()
orig = t.count('{') - t.count('}')
P = []
P.append(('A refill-cap→fail',
'if (novaRefillN9 >= 4) return\n',
'if (novaRefillN9 >= 4) { try { novaFail9("تعذّر التشغيل بعد كل المحاولات") } catch (eRF9: Exception) {} ; return }\n'))
P.append(('B group-fallback',
'''} catch (eS2: Exception) {}
} catch (eS1: Exception) {}
}''',
'''} catch (eS2: Exception) {}
try {
if (novaShadowQ9.size == 0) {
for ((_, lst) in live) {
for (x in lst) {
if (novaShadowQ9.size >= 3) break
var xg: String = x.g ?: ""
if (xg == c.g && x.n != c.n && x.u != null && !x.u.isEmpty()) {
var dup2: Boolean = false
for (s in novaShadowQ9) if (s.n == x.n) dup2 = true
if (!dup2) novaShadowQ9.add(x)
}
}
}
}
} catch (eG9: Exception) {}
} catch (eS1: Exception) {}
}'''))
P.append(('C vars',
'var novaShadowFam9: String = ""\n',
'''var novaShadowFam9: String = ""
var novaXQ9: MutableList<Ch> = ArrayList<Ch>()
var novaXI9: Int = 0
var novaXBuilt9: Boolean = false
var novaXbusy9: Boolean = false
'''))
P.append(('D reset',
'novaOn9 = true\nnovaSeq9++',
'''novaOn9 = true
novaSeq9++
try { novaXQ9.clear(); novaXI9 = 0; novaXBuilt9 = false; novaXbusy9 = false } catch (eXR0: Exception) {}'''))
P.append(('E fail-hook',
'''} catch (eSH: Exception) {}
try {
novaOn9 = false''',
'''} catch (eSH: Exception) {}
try {
if (!novaXBuilt9) { if (!novaXbusy9) { novaXBuilt9 = true; novaXbusy9 = true; novaBuildCross9(msg) }; return }
if (novaXI9 < novaXQ9.size) {
var xC: Ch = novaXQ9.get(novaXI9)
novaXI9++
try { Toast.makeText(this@MainActivity, "📺 بديل ظلي — سرفر ثاني: " + (xC.g ?: ""), Toast.LENGTH_LONG).show() } catch (eTC9: Exception) {}
playNovaPlay(xC, novaPosI9)
return
}
} catch (eXH: Exception) {}
try {
novaOn9 = false'''))
FNEW = open('/tmp/f_func.txt', encoding='utf-8').read()
P.append(('F cross-func', 'private fun novaFail9(msg: String) {\n', FNEW))
ok = True
for name, old, new in P:
    n = t.count(old)
    if n != 1: print(f'FAIL {name}: count={n}'); ok = False; break
    d1 = old.count('{') - old.count('}')
    d2 = new.count('{') - new.count('}')
    if d1 != d2: print(f'FAIL {name}: delta {d1}->{d2}'); ok = False; break
    t = t.replace(old, new, 1)
    print(f'OK {name} ({d1}->{d2})')
if not ok: sys.exit(1)
fin = t.count('{') - t.count('}')
print('delta:', fin, '(orig', orig, ')')
if fin != orig: sys.exit(1)
for m, w in [('novaBuildCross9', 2), ('بديل ظلي — سرفر ثاني', 1), ('novaXQ9', 6)]:
    g = t.count(m)
    print(f'[{m}]={g}', 'OK' if g == w else 'FAIL')
    if g != w: ok = False
if not ok: sys.exit(1)
open(M, 'w', encoding='utf-8').write(t)
print('SAVED chars', len(t))
