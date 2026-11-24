#!/usr/bin/env python3
"""Reconstruct the exact signed154 trial from the153 base and lossless delta. Standard Python only."""
from pathlib import Path
import sys,subprocess,json,hashlib
from restore_design152_apk import apply
from load_signed_delta import load

def main():
    root=Path(__file__).resolve().parent
    info=json.loads((root.parent/'branding154-audit/verification.json').read_text())
    base=root.parent/'.cache/trial153/RabieTV2-v153-ArabicMatches.apk'
    if not base.exists() or hashlib.sha256(base.read_bytes()).hexdigest()!=info['delta_base153_sha256']:
        subprocess.check_call([sys.executable,str(root/'restore_matches153_apk.py'),str(base)])
    old=base.read_bytes()
    if hashlib.sha256(old).hexdigest()!=info['delta_base153_sha256']:raise ValueError('Incorrect153 base')
    data=apply(old,load('RabieTV2-v154-RBrand.bsdiff'))
    if hashlib.sha256(data).hexdigest()!=info['sha256']:raise ValueError('154 SHA256 mismatch')
    dest=Path(sys.argv[1]) if len(sys.argv)>1 else root.parent/'.cache/trial154/RabieTV2-v154-RBrand.apk'
    dest.parent.mkdir(parents=True,exist_ok=True);dest.write_bytes(data);print('154 SHA256 verified:',dest)
if __name__=='__main__':main()
