#!/usr/bin/env python3
"""Restore byte-identical signed155 APK using standard Python only."""
from pathlib import Path
import subprocess,sys,json,hashlib
from restore_design152_apk import apply
from load_signed_delta import load

def main():
    root=Path(__file__).resolve().parent
    info=json.loads((root.parent/'polish155-audit/verification.json').read_text())
    base=root.parent/'.cache/trial154/RabieTV2-v154-RBrand.apk'
    if not base.exists() or hashlib.sha256(base.read_bytes()).hexdigest()!=info['delta_base154_sha256']:
        subprocess.check_call([sys.executable,str(root/'restore_brand154_apk.py'),str(base)])
    old=base.read_bytes()
    if hashlib.sha256(old).hexdigest()!=info['delta_base154_sha256']:raise ValueError('Incorrect154 base')
    data=apply(old,load('RabieTV2-v155-RefinedFocus.bsdiff'))
    if hashlib.sha256(data).hexdigest()!=info['sha256']:raise ValueError('155 SHA mismatch')
    dest=Path(sys.argv[1]) if len(sys.argv)>1 else root.parent/'.cache/trial155/RabieTV2-v155-RefinedFocus.apk'
    dest.parent.mkdir(parents=True,exist_ok=True);dest.write_bytes(data);print('155 SHA256 verified:',dest)
if __name__=='__main__':main()
