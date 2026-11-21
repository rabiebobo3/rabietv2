from pathlib import Path
import requests,hashlib,gzip,base64,json
s=requests.Session();root='https://rabiepro-bb7e9-default-rtdb.firebaseio.com/updates/'
def get(n):
 r=s.get(root+n+'.json',timeout=120);r.raise_for_status();return r.json()
def put(n,obj):
 r=s.put(root+n+'.json',json=obj,timeout=180);r.raise_for_status()
apk=Path('/home/user/deliverables/RabieTV2-v151-LiveRecoveryRefresh-trial.apk').read_bytes()
sha=hashlib.sha256(apk).hexdigest();assert sha==json.loads(Path('/home/user/repair151/verification.json').read_text())['apk_sha256']
ref=get('rabie_tv2_reference_v134/meta')
assert ref['versionCode']==134 and ref['sha']=='8624856d615d19cdd5e4764cbc3d9c06d2958c2aeadd040eadc34e0ecdcae2af'
old=get('rabie_tv2');assert old['meta']['versionCode']==150
assert old['meta']['sha']=='0ed26161c4b2407f8b498c1e170608e2d48116059743ad14b2508b3e9f970421'
put('rabie_tv2_backup_v150',old)
assert get('rabie_tv2_backup_v150/meta')['sha']==old['meta']['sha']
backup=get('rabie_tv2_backup_v150')
backup_raw=gzip.decompress(base64.b64decode(''.join(backup['part_'+str(i)] for i in range(backup['meta']['parts']))))
assert hashlib.sha256(backup_raw).hexdigest()==old['meta']['sha']
Path('/home/user/deliverables/RabieTV2-v150-OfflinePlayerFix.apk').write_bytes(backup_raw)
print('BACKUP_V150_BYTES_VERIFIED',flush=True)
Path('/home/user/repair151/previous-v150.firebase.json.gz').write_bytes(gzip.compress(json.dumps(old).encode()))
data=base64.b64encode(gzip.compress(apk,compresslevel=9)).decode()
parts=[data[i:i+540000] for i in range(0,len(data),540000)]
node={k:v for k,v in old.items() if not k.startswith('part_')}
for i,part in enumerate(parts):node['part_'+str(i)]=part
node['meta']={'versionCode':151,'vname':'6.9-live-recovery-refresh-trial','parts':len(parts),'size':len(apk),'sha':sha,'msg':'v151 تجربة: مهلة ثابتة 6 ثوانٍ للقنوات المباشرة قبل طلب المنقذ عند توقف البث، دون تغيير تشغيل الأفلام والحلقات والتنزيلات. تحديث الرئيسية بالتناوب: كاش ثم جلب جديد من اللوحة والمصدر، مع استعادة القائمة السابقة عند الفشل. v150 محفوظة احتياطيًا. حدّث دون حذف التطبيق.'}
node.setdefault('assets',{})['src_b64']=base64.b64encode(Path('/home/user/deliverables/RabieTV2-v151-LiveRecoveryRefresh-source.zip').read_bytes()).decode()
put('rabie_tv2_candidate_v151',node)
remote=get('rabie_tv2_candidate_v151')
raw=gzip.decompress(base64.b64decode(''.join(remote['part_'+str(i)] for i in range(remote['meta']['parts']))))
assert raw==apk
print('STAGED_BYTES_VERIFIED',flush=True)
# One atomic write: clients never see mixed old/new parts and metadata.
put('rabie_tv2',node)
remote=get('rabie_tv2')
raw=gzip.decompress(base64.b64decode(''.join(remote['part_'+str(i)] for i in range(remote['meta']['parts']))))
assert hashlib.sha256(raw).hexdigest()==sha and remote['meta']['versionCode']==151
Path('/home/user/repair151/published.json').write_text(json.dumps(remote['meta'],ensure_ascii=False,indent=2))
print('PUBLISHED_VERIFIED',json.dumps(remote['meta'],ensure_ascii=False),flush=True)
