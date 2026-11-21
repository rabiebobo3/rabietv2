#!/usr/bin/env python3
"""Read and verify an already-published RabieTV2 APK. Never writes Firebase."""
import argparse,base64,gzip,hashlib,json,urllib.request
from pathlib import Path
p=argparse.ArgumentParser();p.add_argument('--node',default='rabie_tv2');p.add_argument('--output',required=True);p.add_argument('--expected-sha',required=True);a=p.parse_args()
allowed={'rabie_tv2','rabie_tv2_backup_v150','rabie_tv2_backup_v146','rabie_tv2_candidate_v147','rabie_tv2_candidate_v151'}
if a.node not in allowed:raise SystemExit('Unsupported update node; review before extending allowlist')
url='https://rabiepro-bb7e9-default-rtdb.firebaseio.com/updates/'+a.node+'.json'
with urllib.request.urlopen(url,timeout=180) as response:node=json.load(response)
meta=node['meta'];raw=gzip.decompress(base64.b64decode(''.join(node['part_'+str(i)] for i in range(meta['parts']))))
sha=hashlib.sha256(raw).hexdigest()
assert sha==meta['sha']==a.expected_sha,'SHA mismatch: no output written'
assert len(raw)==meta['size'],'Size mismatch'
output=Path(a.output);output.parent.mkdir(parents=True,exist_ok=True);output.write_bytes(raw)
print(json.dumps({'versionCode':meta['versionCode'],'size':len(raw),'sha256':sha,'file':str(output)},indent=2))
