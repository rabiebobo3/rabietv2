#!/usr/bin/env python3
"""Restore original frozen154 ZIP losslessly. Base155 ZIP is independent, no circular restore."""
from pathlib import Path
import sys,json,hashlib
from restore_design152_apk import apply

def main():
    root=Path(__file__).resolve().parent
    info=json.loads((root.parent/'polish155-audit/frozen154.json').read_text())
    source=root/'RabieTV2-v155-FROZEN-source.zip'
    if not source.exists():
        import subprocess
        source=root.parent/'.cache/frozen155-source.zip'
        subprocess.check_call([sys.executable,str(root/'restore_frozen155_source.py'),str(source)])
    base=source.read_bytes()
    if hashlib.sha256(base).hexdigest()!=info['persistent155_source_zip_sha256']:raise ValueError('Incorrect155 ZIP base')
    data=apply(base,(root/'RabieTV2-v154-FROZEN-source.bsdiff').read_bytes())
    if hashlib.sha256(data).hexdigest()!=info['original_frozen_zip_sha256']:raise ValueError('154 ZIP SHA mismatch')
    dest=Path(sys.argv[1]) if len(sys.argv)>1 else root.parent/'.cache/frozen154-source-restored.zip'
    dest.parent.mkdir(parents=True,exist_ok=True);dest.write_bytes(data);print('Frozen154 source SHA256 verified:',dest)
if __name__=='__main__':main()
