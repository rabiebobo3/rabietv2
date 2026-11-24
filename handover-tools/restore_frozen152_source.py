#!/usr/bin/env python3
"""Restore byte-identical152source from frozen151archive + lossless delta; stdlib only."""
from pathlib import Path
import tarfile,hashlib,json,sys
from restore_design152_apk import apply

def main():
 root=Path(__file__).resolve().parent
 info=json.loads((root.parent/'dlna162-audit/source152-lossless-preservation.json').read_text())
 with tarfile.open(root.parent/info['base_archive']) as t:
  base=t.extractfile(info['base_member']).read()
 if hashlib.sha256(base).hexdigest()!=info['base_sha256']:raise ValueError('Wrong151source')
 data=apply(base,(root/'RabieTV2-v152-FROZEN-source.bsdiff').read_bytes())
 if hashlib.sha256(data).hexdigest()!=info['source152_sha256']:raise ValueError('152source SHA mismatch')
 dest=Path(sys.argv[1]) if len(sys.argv)>1 else root.parent/'.cache/frozen152-source.zip'
 dest.parent.mkdir(parents=True,exist_ok=True);dest.write_bytes(data);print('Frozen152source SHA256 verified:',dest)
if __name__=='__main__':main()
