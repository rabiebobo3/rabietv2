from pathlib import Path
import re,json,hashlib
home=Path('/home/user');r=home/'rebuild184';project=r/'source';cache=home/'.gradle/caches/modules-2/files-2.1'
components=[('org.jetbrains.kotlin','kotlin-compiler-embeddable','1.9.22'),('org.jetbrains.kotlin','kotlin-stdlib','1.9.22'),('org.jetbrains.kotlin','kotlin-script-runtime','1.9.22'),('org.jetbrains.kotlin','kotlin-reflect','1.6.10'),('org.jetbrains.intellij.deps','trove4j','1.0.20200330'),('org.jetbrains','annotations','13.0')]
paths=[]
for group,artifact,version in components:
 matches=list((cache/group/artifact/version).glob('*/*.jar'))
 if not matches:
  import urllib.request
  p=r/'compiler-deps'/f'{artifact}-{version}.jar';p.parent.mkdir(exist_ok=True)
  urllib.request.urlretrieve('https://repo.maven.apache.org/maven2/'+group.replace('.','/')+'/'+artifact+'/'+version+'/'+p.name,p);matches=[p]
 paths.append(str(matches[0]))
(r/'compiler-classpath.txt').write_text(':'.join(paths))
cp=(r/'release-classpath.txt').read_text();cp=re.sub(r'[^:]+/domain/build/\.transforms/[^:]+/transformed/jetified-domain.jar',str(project/'domain/build/libs/domain.jar'),cp)
(r/'release-classpath.txt').write_text(cp)
args=['-no-stdlib','-no-reflect','-jvm-target','17','-classpath',cp,'-d',str(r/'compiled-release')]+[str(p) for p in (project/'app/src/main').rglob('*') if p.suffix in {'.kt','.java'}]+[str(p) for p in (project/'app/build/generated').rglob('*.java')]
(r/'compile-release.args').write_text('\n'.join('"'+s.replace('\\','\\\\').replace('"','\\"')+'"' for s in args))
hashes={str(p.relative_to(project/'app')):hashlib.sha256(p.read_bytes()).hexdigest() for p in (project/'app/src/main').rglob('*.kt')};(r/'compiled-source-hashes.json').write_text(json.dumps(hashes,indent=2))
print('Compiler ready; sources',len(hashes),'missing dependencies',[s for s in cp.split(':') if not Path(s).exists()])
