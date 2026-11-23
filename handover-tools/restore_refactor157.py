#!/usr/bin/env python3
"""Reconstruct exact signed157 trial APK or --source ZIP, using standard Python only."""
from pathlib import Path
import subprocess,sys,json,hashlib
from restore_design152_apk import apply

def main():
    root=Path(__file__).resolve().parent
    info=json.loads((root.parent/'refactor-review/verification157.json').read_text())
    source='--source' in sys.argv
    if source:
        base=root.parent/'.cache/frozen156-source.zip'
        subprocess.check_call([sys.executable,str(root/'restore_fix156.py'),'--source'])
        expected_base=info['source_base156_zip_sha256'];expected=info['source157_zip_sha256']
        delta=root/'RabieTV2-v157-source.bsdiff';dest=root.parent/'.cache/frozen157-source.zip'
    else:
        base=root.parent/'.cache/trial156/RabieTV2-v156-RefreshOrderFix.apk'
        if not base.exists() or hashlib.sha256(base.read_bytes()).hexdigest()!=info['delta_base156_sha256']:
            subprocess.check_call([sys.executable,str(root/'restore_fix156.py')])
        expected_base=info['delta_base156_sha256'];expected=info['sha256']
        delta=root/'RabieTV2-v157-RefactorTrial.bsdiff';dest=root.parent/'.cache/trial157/RabieTV2-v157-RefactorTrial.apk'
    raw=base.read_bytes()
    if hashlib.sha256(raw).hexdigest()!=expected_base:raise ValueError('Wrong156base')
    data=apply(raw,delta.read_bytes())
    if hashlib.sha256(data).hexdigest()!=expected:raise ValueError('157SHA mismatch')
    dest.parent.mkdir(parents=True,exist_ok=True);dest.write_bytes(data);print('157 exact SHA256 verified:',dest)
if __name__=='__main__':main()
