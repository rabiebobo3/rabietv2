#!/usr/bin/env python3
"""Restore exact signed v152 trial APK, using frozen151 + small lossless patch.
Python standard library only. Run next to the handover TAR.XZ and .bsdiff file.
Default output is ../.cache/trial152/RabieTV2-v152-design-trial1.apk to protect workspace quota.
Pass another output pathname as the first argument to save elsewhere.
"""
from pathlib import Path
from load_signed_delta import load
import bz2, tarfile, hashlib, sys

def num(b):
    value=int.from_bytes(b,'little') & ((1<<63)-1)
    return -value if b[7]&128 else value

def apply(old,p):
    if p[:8]!=b'BSDIFF40':raise ValueError('Invalid patch header')
    a,b,n=(num(p[i:i+8]) for i in (8,16,24))
    controls=bz2.decompress(p[32:32+a]);diff=bz2.decompress(p[32+a:32+a+b]);extra=bz2.decompress(p[32+a+b:])
    out=bytearray();op=cp=dp=ep=0
    while len(out)<n:
        x,y,z=(num(controls[cp+i:cp+i+8]) for i in (0,8,16));cp+=24
        if x<0 or y<0 or len(out)+x+y>n:raise ValueError('Invalid patch bounds')
        block=bytearray(diff[dp:dp+x]);dp+=x
        for i in range(x):
            if 0<=op+i<len(old):block[i]=(block[i]+old[op+i])&255
        out.extend(block);op+=x;out.extend(extra[ep:ep+y]);ep+=y;op+=z
    return bytes(out)

def main():
    root=Path(__file__).resolve().parent
    with tarfile.open(root/'RabieTV2-HANDOVER-v151-with-Admin.tar.xz','r:xz') as t:
        m=next(x for x in t.getmembers() if x.name.endswith('/apks/RabieTV2-v151.apk'))
        base=t.extractfile(m).read()
    if hashlib.sha256(base).hexdigest()!='4ef08fd11df72ef81d4d730e471b1eccbb111735ec1e32a8e8a54a77bb9c8852':raise ValueError('Wrong151 base')
    data=apply(base,load('RabieTV2-v152-design-trial1.bsdiff'))
    # Expected digest is persisted independently in the audit file.
    import json
    expected=json.loads((root.parent/'redesign-audit/artifact152.json').read_text())['sha256']
    if hashlib.sha256(data).hexdigest()!=expected:raise ValueError('Reconstruction hash mismatch')
    dest=Path(sys.argv[1]) if len(sys.argv)>1 else root.parent/'.cache/trial152/RabieTV2-v152-design-trial1.apk'
    dest.parent.mkdir(parents=True,exist_ok=True);dest.write_bytes(data);print('SHA256 verified:',dest)
if __name__=='__main__':main()
