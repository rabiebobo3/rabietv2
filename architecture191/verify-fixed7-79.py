from pathlib import Path
import zipfile,json,hashlib
r=Path(__file__).resolve().parent;root=r/'fixed7-work/source'
with zipfile.ZipFile(r.parent/'google_drive/RabieTV2-191-fixed7.zip')as z:base={n[7:]:z.read(n)for n in z.namelist()if n.startswith('source/')and not n.endswith('/')and n!='source/local.properties'}
cur={str(p.relative_to(root)):p.read_bytes()for p in root.rglob('*')if p.is_file()and not set(p.relative_to(root).parts)&{'build','.gradle'}and p.name!='local.properties'}
changed=sorted(n for n in base.keys()&cur.keys()if base[n]!=cur[n]);added=sorted(cur.keys()-base.keys());assert not base.keys()-cur.keys()
expected=['app/src/main/java/com/rabie/tv2/core/diagnostics/Diag.java','app/src/main/java/com/rabie/tv2/features/main/MainActivity.kt','app/src/main/java/com/rabie/tv2/features/sources/MainXtream.kt','domain/src/main/kotlin/com/rabie/tv2/domain/catalogue/XtreamCatalogueLoader.kt']
assert changed==sorted(expected),changed
assert added==sorted(['app/src/test/java/com/rabie/tv2/core/diagnostics/DiagSnapshotTest.java','domain/src/test/kotlin/com/rabie/tv2/domain/catalogue/XtreamCompletion191Test.kt'])
q=json.loads((r/'xtream-completion78-proof.json').read_text());path=expected[2];assert base[path].decode().replace(q['old'],q['new'],1)==cur[path].decode()
assert base[expected[3]].decode()==q['domain_before'];assert cur[expected[3]].decode()==q['domain_after']
path=expected[1];assert base[path].decode().replace('com.rabie.tv2.BuildConfig.TMDB_API_KEY internal lateinit var groupAdapter','com.rabie.tv2.BuildConfig.TMDB_API_KEY\ninternal lateinit var groupAdapter',1)==cur[path].decode()
proof=json.loads((r/'fixed7-merge79-proof.json').read_text());assert base[expected[0]].decode()==proof['diag_before'];assert cur[expected[0]].decode()==proof['diag_after']
report=dict(baseline='user fixed7 MD5 127b1ecd078615abe6aa354384e55b6d',changed=changed,added=added,deleted=[],all_other_files='byte-identical to fixed7;includes Cast/DLNA/playback/MAC/M3U/resources/manifest/build config/docs/workflow',device_test=False)
(r/'fixed7-79-scope.json').write_text(json.dumps(report,indent=2));print('PASS',json.dumps(report,indent=2))
