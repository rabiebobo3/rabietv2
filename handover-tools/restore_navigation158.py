#!/usr/bin/env python3
"""Restore exact158 signed APK or --source ZIP. Standard Python library only."""
from pathlib import Path
import subprocess,sys,json,hashlib
from restore_design152_apk import apply

def main():
    root=Path(__file__).resolve().parent
    info=json.loads((root.parent/'navigation158-audit/verification.json').read_text())
    source='--source' in sys.argv
    if source:
        base=root.parent/'.cache/frozen157-source.zip'
        subprocess.check_call([sys.executable,str(root/'restore_refactor157.py'),'--source'])
        expected_base=info['source_base157_zip_sha256'];expected=info['source158_zip_sha256']
        delta=root/'RabieTV2-v158-source.bsdiff';dest=root.parent/'.cache/frozen158-source.zip'
    else:
        base=root.parent/'.cache/trial157/RabieTV2-v157-RefactorTrial.apk'
        if not base.exists() or hashlib.sha256(base.read_bytes()).hexdigest()!=info['delta_base157_sha256']:
            subprocess.check_call([sys.executable,str(root/'restore_refactor157.py')])
        expected_base=info['delta_base157_sha256'];expected=info['sha256']
        delta=root/'RabieTV2-v158-RetainedCatalogue.bsdiff';dest=root.parent/'.cache/trial158/RabieTV2-v158-RetainedCatalogue.apk'
    raw=base.read_bytes()
    if hashlib.sha256(raw).hexdigest()!=expected_base:raise ValueError('Wrong157base')
    data=apply(raw,delta.read_bytes())
    if hashlib.sha256(data).hexdigest()!=expected:raise ValueError('158SHA mismatch')
    dest.parent.mkdir(parents=True,exist_ok=True);dest.write_bytes(data);print('158 exact SHA256 verified:',dest)
if __name__=='__main__':main()
