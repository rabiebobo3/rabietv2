"""Load a lossless signed-artifact delta locally or from its verified private Git backup.
Standard library only. Network + existing local GIT-REPO.md access is needed if not cached.
No signing keys are stored in this backup. Never print credentials.
"""
from pathlib import Path
import urllib.request,json,re,base64,hashlib

def load(name):
 root=Path(__file__).resolve().parent
 info=json.loads((root/'remote-signed-deltas.json').read_text())
 spec=info['artifacts'][name]
 local=root/name
 cache=root.parent/'.cache/verified-signed-deltas'/name
 for path in [local,cache]:
  if path.exists():
   raw=path.read_bytes()
   if hashlib.sha256(raw).hexdigest()==spec['sha256']:return raw
 access=(root.parent/'GIT-REPO.md').read_text()
 token=re.search(r'ghp_[A-Za-z0-9]+',access)
 if not token:raise RuntimeError('Private backup access missing; restore the local signed delta first')
 url='https://api.github.com/repos/'+info['repository']+'/git/blobs/'+spec['blob_sha']
 req=urllib.request.Request(url,headers={'Authorization':'Bearer '+token.group(),'Accept':'application/vnd.github+json','User-Agent':'VerifiedArtifactRestorer'})
 try:
  with urllib.request.urlopen(req,timeout=90) as response:data=json.load(response)
 except Exception:raise RuntimeError('Private artifact backup unavailable; no artifact modified') from None
 raw=base64.b64decode(data['content'])
 if len(raw)!=spec['size'] or hashlib.sha256(raw).hexdigest()!=spec['sha256']:raise ValueError('Signed delta backup hash mismatch')
 cache.parent.mkdir(parents=True,exist_ok=True);cache.write_bytes(raw);return raw
