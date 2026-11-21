from pathlib import Path
import zipfile,json,re
root=Path('/home/user/tv2-live151')
with zipfile.ZipFile('/home/user/deliverables/RabieTV2-v150-OfflinePlayerFix-source.zip') as z:
    changed=[]
    for name in z.namelist():
        if name.startswith('app/src/main/') and not name.endswith('/'):
            p=root/name
            assert p.exists(),name
            if p.read_bytes()!=z.read(name):changed.append(name)
    assert set(changed)=={'app/src/main/java/com/rabie/tv2/MainActivity.kt','app/src/main/java/com/rabie/tv2/HomeActivity.kt'},changed
    path='app/src/main/java/com/rabie/tv2/MainActivity.kt'
    original=z.read(path).decode(); current=(root/path).read_text()
    def method(src,name):
        m=re.search(r'\bfun\s+'+re.escape(name)+r'\s*\(',src);assert m,name
        start=m.start();i=src.index('{',m.end());depth=0;mode='code'
        while i<len(src):
            c=src[i];n=src[i:i+2]
            if mode=='line':
                if c=='\n':mode='code'
            elif mode=='block':
                if n=='*/':mode='code';i+=1
            elif mode in ('"',"'"):
                if c=='\\':i+=1
                elif c==mode:mode='code'
            elif mode=='triple':
                if src[i:i+3]=='"""':mode='code';i+=2
            elif n=='//':mode='line';i+=1
            elif n=='/*':mode='block';i+=1
            elif src[i:i+3]=='"""':mode='triple';i+=2
            elif c in ('"',"'"):mode=c
            elif c=='{':depth+=1
            elif c=='}':
                depth-=1
                if depth==0:return src[start:i+1]
            i+=1
        raise AssertionError(name)
    protected=['playChannel','playStalkerMovie','playStalkerEpisode','loadAndPlayEpisode','playNovaPlay','reprepareCurrent','playBackupAt116','processRescueSnap116','processBackupSnap116','playOnCast','playLiveCast142','dlnaSend','dlnaDiscoverAndPlay','ensureDlnaProxy']
    checked=[]
    for name in protected:
        if re.search(r'\bfun\s+'+name+r'\s*\(',original):
            assert method(original,name)==method(current,name),name
            checked.append(name)
    report={'baseline':150,'changed_existing_main_files':changed,'protected_methods_byte_identical':checked,'all_other_original_main_files_including_offline_Cast_DLNA_proxy_manifest_and_layouts_unchanged':True}
    Path('/home/user/repair151/scope.json').write_text(json.dumps(report,indent=2))
    print(json.dumps(report,indent=2))
