#!/usr/bin/env python3
"""Restore original independent155 source ZIP exactly from152 frozen ZIP and lossless patch."""
from pathlib import Path
import sys,json,hashlib
from restore_design152_apk import apply

def main():
    root=Path(__file__).resolve().parent
    info=json.loads((root.parent/'refresh156-audit/source155-consolidation.json').read_text())
    import subprocess
    basepath=root.parent/'.cache/frozen152-source.zip'
    subprocess.check_call([sys.executable,str(root/'restore_frozen152_source.py')])
    base=basepath.read_bytes()
    if hashlib.sha256(base).hexdigest()!=info['base152_sha256']:raise ValueError('Wrong152 source')
    data=apply(base,(root/'RabieTV2-v155-FROZEN-source.bsdiff').read_bytes())
    if hashlib.sha256(data).hexdigest()!=info['source155_sha256']:raise ValueError('155 source SHA mismatch')
    dest=Path(sys.argv[1]) if len(sys.argv)>1 else root.parent/'.cache/frozen155-source.zip'
    dest.parent.mkdir(parents=True,exist_ok=True);dest.write_bytes(data);print('Frozen155 source SHA256 verified:',dest)
if __name__=='__main__':main()
