#!/usr/bin/env python3
"""Restore byte-identical frozen153 source ZIP (keys excluded). Standard Python only."""
from pathlib import Path
import sys,json,hashlib
from restore_design152_apk import apply

def main():
    root=Path(__file__).resolve().parent
    info=json.loads((root.parent/'branding154-audit/source153-persistence.json').read_text())
    import subprocess
    basepath=root.parent/'.cache/frozen152-source.zip'
    subprocess.check_call([sys.executable,str(root/'restore_frozen152_source.py')])
    base=basepath.read_bytes()
    if hashlib.sha256(base).hexdigest()!=info['base152_zip_sha256']:raise ValueError('Incorrect152 source base')
    data=apply(base,(root/'RabieTV2-v153-FROZEN-source.bsdiff').read_bytes())
    if hashlib.sha256(data).hexdigest()!=info['original153_zip_sha256']:raise ValueError('153 ZIP SHA mismatch')
    dest=Path(sys.argv[1]) if len(sys.argv)>1 else root.parent/'.cache/frozen153-source.zip'
    dest.parent.mkdir(parents=True,exist_ok=True);dest.write_bytes(data);print('Frozen153 source SHA256 verified:',dest)
if __name__=='__main__':main()
