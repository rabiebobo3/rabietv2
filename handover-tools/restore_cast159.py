#!/usr/bin/env python3
"""Restore exact159 signed APK or --source ZIP. Standard Python library only."""
from pathlib import Path
import subprocess,sys,json,hashlib
from restore_design152_apk import apply

def main():
    root=Path(__file__).resolve().parent
    info=json.loads((root.parent/'cast159-audit/verification.json').read_text())
    source='--source' in sys.argv
    if source:
        base=root.parent/'.cache/frozen158-source.zip'
        subprocess.check_call([sys.executable,str(root/'restore_navigation158.py'),'--source'])
        expected_base=info['source_base158_zip_sha256'];expected=info['source159_zip_sha256']
        delta=root/'RabieTV2-v159-source.bsdiff';dest=root.parent/'.cache/frozen159-source.zip'
    else:
        base=root.parent/'.cache/trial158/RabieTV2-v158-RetainedCatalogue.apk'
        if not base.exists() or hashlib.sha256(base.read_bytes()).hexdigest()!=info['delta_base158_sha256']:
            subprocess.check_call([sys.executable,str(root/'restore_navigation158.py')])
        expected_base=info['delta_base158_sha256'];expected=info['sha256']
        delta=root/'RabieTV2-v159-LiveCast.bsdiff';dest=root.parent/'.cache/trial159/RabieTV2-v159-LiveCast.apk'
    raw=base.read_bytes()
    if hashlib.sha256(raw).hexdigest()!=expected_base:raise ValueError('Wrong158base')
    data=apply(raw,delta.read_bytes())
    if hashlib.sha256(data).hexdigest()!=expected:raise ValueError('159SHA mismatch')
    dest.parent.mkdir(parents=True,exist_ok=True);dest.write_bytes(data);print('159 exact SHA256 verified:',dest)
if __name__=='__main__':main()
