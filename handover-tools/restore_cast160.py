#!/usr/bin/env python3
"""Restore exact160 signed APK or --source ZIP. Standard Python library only."""
from pathlib import Path
import subprocess,sys,json,hashlib
from restore_design152_apk import apply

def main():
    root=Path(__file__).resolve().parent
    info=json.loads((root.parent/'cast160-audit/verification.json').read_text())
    source='--source' in sys.argv
    if source:
        base=root.parent/'.cache/frozen159-source.zip'
        subprocess.check_call([sys.executable,str(root/'restore_cast159.py'),'--source'])
        expected_base=info['source_base159_zip_sha256'];expected=info['source160_zip_sha256']
        delta=root/'RabieTV2-v160-source.bsdiff';dest=root.parent/'.cache/frozen160-source.zip'
    else:
        base=root.parent/'.cache/trial159/RabieTV2-v159-LiveCast.apk'
        if not base.exists() or hashlib.sha256(base.read_bytes()).hexdigest()!=info['delta_base159_sha256']:
            subprocess.check_call([sys.executable,str(root/'restore_cast159.py')])
        expected_base=info['delta_base159_sha256'];expected=info['sha256']
        delta=root/'RabieTV2-v160-LiveCast.bsdiff';dest=root.parent/'.cache/trial160/RabieTV2-v160-LiveCast.apk'
    raw=base.read_bytes()
    if hashlib.sha256(raw).hexdigest()!=expected_base:raise ValueError('Wrong159base')
    data=apply(raw,delta.read_bytes())
    if hashlib.sha256(data).hexdigest()!=expected:raise ValueError('160SHA mismatch')
    dest.parent.mkdir(parents=True,exist_ok=True);dest.write_bytes(data);print('160 exact SHA256 verified:',dest)
if __name__=='__main__':main()
