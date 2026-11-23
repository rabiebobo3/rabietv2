#!/usr/bin/env python3
"""Restore exact156 signed APK (default) or source ZIP (--source); standard Python only."""
from pathlib import Path
import subprocess,sys,json,hashlib
from restore_design152_apk import apply

def main():
    root=Path(__file__).resolve().parent
    info=json.loads((root.parent/'refresh156-audit/verification.json').read_text())
    source='--source' in sys.argv
    if source:
        base=root.parent/'.cache/frozen155-source.zip'
        subprocess.check_call([sys.executable,str(root/'restore_frozen155_source.py'),str(base)])
        expected_base=info['source_base155_zip_sha256'];expected=info['source156_zip_sha256']
        delta=root/'RabieTV2-v156-source.bsdiff';dest=root.parent/'.cache/frozen156-source.zip'
    else:
        base=root.parent/'.cache/trial155/RabieTV2-v155-RefinedFocus.apk'
        if not base.exists() or hashlib.sha256(base.read_bytes()).hexdigest()!=info['delta_base155_sha256']:
            subprocess.check_call([sys.executable,str(root/'restore_polish155_apk.py'),str(base)])
        expected_base=info['delta_base155_sha256'];expected=info['sha256']
        delta=root/'RabieTV2-v156-RefreshOrderFix.bsdiff';dest=root.parent/'.cache/trial156/RabieTV2-v156-RefreshOrderFix.apk'
    raw=base.read_bytes()
    if hashlib.sha256(raw).hexdigest()!=expected_base:raise ValueError('Incorrect base')
    data=apply(raw,delta.read_bytes())
    if hashlib.sha256(data).hexdigest()!=expected:raise ValueError('156 SHA mismatch')
    dest.parent.mkdir(parents=True,exist_ok=True);dest.write_bytes(data);print('156 exact SHA256 verified:',dest)
if __name__=='__main__':main()
