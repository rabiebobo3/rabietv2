from pathlib import Path
import subprocess,re,sys,json
r=Path('/home/user/rebuild184');p=r/'source';java='/home/user/toolchain/jdk/bin/java';javac='/home/user/toolchain/jdk/bin/javac';compiler=(r/'compiler-classpath.txt').read_text()
def run(args,log):
 result=subprocess.run(args,cwd=p,capture_output=True,text=True);(r/log).write_text(result.stdout+result.stderr)
 print(log,'exit',result.returncode,flush=True)
 if result.returncode:print((result.stdout+result.stderr)[-6000:],flush=True);sys.exit(result.returncode)
def compile_kotlin(sources,out,cp,log,friend=None):
 args=['-no-stdlib','-no-reflect','-jvm-target','17','-classpath',cp,'-d',str(out)]+(['-Xfriend-paths='+str(friend)] if friend else [])+[str(s) for s in sources]
 a=r/(log+'.args');a.write_text('\n'.join('"'+x+'"' for x in args))
 run([java,'-Xmx440m','-XX:MaxMetaspaceSize=192m','-XX:ReservedCodeCacheSize=48m','-XX:+UseSerialGC','-cp',compiler,'org.jetbrains.kotlin.cli.jvm.K2JVMCompiler','@'+str(a)],log)
def junit(sources,cp,log):
 classes=[]
 for f in sources:
  text=f.read_text()
  if '@Test' in text or '@org.junit.Test' in text:classes.append(re.search(r'package\s+([\w.]+)',text).group(1)+'.'+f.stem)
 run([java,'-Xmx128m','-cp',cp,'org.junit.runner.JUnitCore']+classes,log)
 text=(r/log).read_text();match=re.search(r'OK \((\d+) tests\)',text);assert match,text[-1000:];return int(match.group(1))
releasecp=(r/'release-classpath.txt').read_text();main=r/'compiled-release';mainjava=r/'compiled-java';mainjava.mkdir(exist_ok=True)
java_sources=list((p/'app/src/main').rglob('*.java'));run([javac,'-J-Xmx128m','-source','17','-target','17','-cp',str(main)+':'+releasecp,'-d',str(mainjava)]+[str(x) for x in java_sources],'main-javac.log')
extra=[x for x in (r/'test-classpath.txt').read_text().split(':') if Path(x).exists()]
# Real JVM JSON precedes Android stubs.
jsonjar=next(x for x in extra if x.endswith('json-20240303.jar'))
cp=':'.join([jsonjar,str(main),str(mainjava)]+extra+[releasecp])
tests=[s for s in (p/'app/src/test').rglob('*') if s.suffix in {'.kt','.java'}];out=r/'compiled-tests';out.mkdir(exist_ok=True)
compile_kotlin(tests,out,cp,'app-test-compile.log',main)
testjava=r/'compiled-test-java';testjava.mkdir(exist_ok=True)
run([javac,'-J-Xmx128m','-source','17','-target','17','-cp',str(out)+':'+cp,'-d',str(testjava)]+[str(x) for x in tests if x.suffix=='.java'],'app-test-javac.log')
appcount=junit(tests,str(p/'app/src/test/resources')+':'+str(testjava)+':'+str(out)+':'+cp,'app-junit.txt')
domains=[s for s in (p/'domain/src/test').rglob('*.kt')];domainout=r/'compiled-domain-tests';domainout.mkdir(exist_ok=True)
compile_kotlin(domains,domainout,cp,'domain-test-compile.log')
domaincount=junit(domains,str(domainout)+':'+cp,'domain-junit.txt')
(r/'test-results.json').write_text(json.dumps({'app_tests':appcount,'domain_tests':domaincount,'total':appcount+domaincount,'failures':0,'real_device_test':False},indent=2))
print('ALL TESTS PASS',appcount,domaincount,flush=True)
