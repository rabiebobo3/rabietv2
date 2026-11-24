#!/usr/bin/env python3
"""Restore exact162 signed APK or --source ZIP. Standard Python library only."""
from pathlib import Path
import subprocess,sys,json,hashlib
from restore_design152_apk import apply

def main():
    root=Path(__file__).resolve().parent
    info=json.loads((root.parent/'dlna162-audit/verification.json').read_text())
    source='--source' in sys.argv
    if source:
        base=root.parent/'.cache/frozen161-source.zip'
        subprocess.check_call([sys.executable,str(root/'restore_dlna161.py'),'--source'])
        expected_base=info['source_base161_zip_sha256'];expected=info['source162_zip_sha256']
        delta=root/'RabieTV2-v162-source.bsdiff';dest=root.parent/'.cache/frozen162-source.zip'
    else:
        base=root.parent/'.cache/trial161/RabieTV2-v161-LiveCast.apk'
        if not base.exists() or hashlib.sha256(base.read_bytes()).hexdigest()!=info['delta_base161_sha256']:
            subprocess.check_call([sys.executable,str(root/'restore_dlna161.py')])
        expected_base=info['delta_base161_sha256'];expected=info['sha256']
        delta=root/'RabieTV2-v162-DLNAEndpoint.bsdiff';dest=root.parent/'.cache/trial162/RabieTV2-v162-DLNAEndpoint.apk'
    raw=base.read_bytes()
    if hashlib.sha256(raw).hexdigest()!=expected_base:raise ValueError('Wrong161base')
    data=apply(raw,delta.read_bytes())
    if hashlib.sha256(data).hexdigest()!=expected:raise ValueError('162SHA mismatch')
    dest.parent.mkdir(parents=True,exist_ok=True);dest.write_bytes(data);print('162 exact SHA256 verified:',dest)
if __name__=='__main__':main()
