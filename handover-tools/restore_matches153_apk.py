#!/usr/bin/env python3
"""Reconstruct the signed v153 APK with Python standard library, without Android tools.
Keep this script, restore_design152_apk.py, both152/153 .bsdiff patches, the151 handover TAR and the audit folders together.
Default output: ../.cache/trial153/RabieTV2-v153-ArabicMatches.apk (cache is not snapshot-persisted).
"""
from pathlib import Path
import sys,subprocess,json,hashlib
from restore_design152_apk import apply

def main():
    root=Path(__file__).resolve().parent
    base=root.parent/'.cache/trial152/RabieTV2-v152-design-trial1.apk'
    info=json.loads((root.parent/'matches153-audit/verification.json').read_text())
    if not base.exists() or hashlib.sha256(base.read_bytes()).hexdigest()!=info['delta_base_sha256']:
        subprocess.check_call([sys.executable,str(root/'restore_design152_apk.py'),str(base)])
    old=base.read_bytes()
    if hashlib.sha256(old).hexdigest()!=info['delta_base_sha256']:raise ValueError('Incorrect152 base')
    data=apply(old,(root/'RabieTV2-v153-ArabicMatches.bsdiff').read_bytes())
    if hashlib.sha256(data).hexdigest()!=info['sha256']:raise ValueError('153 SHA256 mismatch')
    dest=Path(sys.argv[1]) if len(sys.argv)>1 else root.parent/'.cache/trial153/RabieTV2-v153-ArabicMatches.apk'
    dest.parent.mkdir(parents=True,exist_ok=True);dest.write_bytes(data);print('153 SHA256 verified:',dest)
if __name__=='__main__':main()
