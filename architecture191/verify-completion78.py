from pathlib import Path
import json,zipfile,re
r=Path(__file__).resolve().parent;root=r/'restored77/source';q=json.loads((r/'xtream-completion78-proof.json').read_text());app='app/src/main/java/com/rabie/tv2/features/sources/MainXtream.kt';domain='domain/src/main/kotlin/com/rabie/tv2/domain/catalogue/XtreamCatalogueLoader.kt';test='domain/src/test/kotlin/com/rabie/tv2/domain/catalogue/XtreamCompletion191Test.kt'
with zipfile.ZipFile(r/'RabieTV2-191-trial77-source.zip') as z:
 base={n[7:]:z.read(n)for n in z.namelist()if n.startswith('source/') and not n.endswith('/')}
current={str(p.relative_to(root)):p.read_bytes()for p in root.rglob('*')if p.is_file() and not set(p.relative_to(root).parts)&{'build','.gradle'} and p.name!='local.properties'}
assert set(current)-set(base)=={test}
assert not set(base)-set(current)
assert {p for p in base if base[p]!=current[p]}=={app,domain}
assert base[app].decode()==q['app_before'] and base[domain].decode()==q['domain_before']
assert q['app_before'].replace(q['old'],q['new'],1)==q['app_after']==current[app].decode()
assert q['domain_before'].replace(q['marker'],q['method']+q['marker'],1)==q['domain_after']==current[domain].decode()
oldLive=q['old'].split('"live" -> runOnUiThread {',1)[1].split('\n                "movie" -> {',1)[0].rsplit('}',1)[0]
assert oldLive==q['live']
assert 'liveReady = { runOnUiThread {'+oldLive+' } }' in q['new']
assert 'vodReady116 = true' in q['old'] and 'seriesReady116 = true' in q['old']
assert 'if (completed == "movie") vodReady116 = true else seriesReady116 = true' in q['new']
assert q['old'].count('try { saveSmartCache() } catch (_: Exception) {}')==3
assert q['method'].count('try { save() } catch (_: Exception) {}')==2
assert 'runOnUiThread { try { if (isCurrent() && currentMode == completed) renderGallery(currentPid) } catch (_: Exception) {} }' in q['new']
for kind in ['movie','series']:
 assert 'runOnUiThread { try { if (isCurrent() && currentMode == "'+kind+'") renderGallery(currentPid) } catch (_: Exception) {} }' in q['old']
print('PASS: pinned77 baseline, exactly2modified/1added; liveUI body verbatim; ordered readiness/save/dispatch effects; all other source files byte-identical. NOT Android build/device acceptance.')
