# تشغيل: من جذر المصدر  python3 tools/measure_main_activity.py
# يقيس أعضاء MainActivity في العمق الأول: lateinit / مفوَّضة (by) / موجّهات (get()) / حقول حالة خام.
import re,sys,json,glob
from pathlib import Path
ROOT = Path(__file__).resolve().parents[1]
def scan(path):
    target = ROOT / path
    if not target.is_file():
        raise SystemExit(f'MainActivity source not found: {target}')
    s=target.read_text(encoding='utf-8')
    start=s.index('class MainActivity')
    i=s.index('{',start)+1
    n=len(s); depth=1; par=0
    props=[];funs=[];classes=[]
    line_start=i
    def at_depth1_decl(pos):
        return depth==1 and par==0
    while i<n and depth>=1:
        c=s[i]
        if s.startswith('//',i):
            j=s.find('\n',i); i=j if j!=-1 else n; continue
        if s.startswith('/*',i):
            j=s.find('*/',i+2); i=j+2; continue
        if s.startswith('"""',i):
            j=s.find('"""',i+3); i=j+3; continue
        if c=='"':
            i+=1
            while i<n and s[i]!='"':
                if s[i]=='\\': i+=1
                i+=1
            i+=1; continue
        if c=="'":
            j=i+1
            j+= 2 if s[j]=='\\' else 1
            if s[j:j+1]=="'": i=j+1; continue
        if depth==1 and par==0:
            m=re.compile(r'(?<![\w.])(var|val)\s+(\w+)').match(s,i)
            if m and (i==0 or not s[i-1].isalnum()):
                # modifiers: look back to start of statement
                k=i
                while k>0 and s[k-1] not in '\n;{}': k-=1
                mods=s[k:i]
                # tail until end of statement (newline or ;) at depth 1 -> approximate with line
                e=s.find('\n',i); tail=s[i:e if e!=-1 else n]
                nxt=s[e+1:e+120].lstrip() if e!=-1 else ''
                props.append((m.group(2),mods.strip(),tail,nxt)); 
            m2=re.compile(r'(?<![\w.])fun\s+(?:<[^>]*>\s*)?(?:[\w.]+\.)?(\w+)\s*\(').match(s,i)
            if m2: funs.append(m2.group(1))
            m3=re.compile(r'(?<![\w.])(inner\s+)?(?:data\s+)?(class|interface|object)\s+(\w+)').match(s,i)
            if m3 and not s[max(0,i-6):i].endswith('::'): classes.append((m3.group(3),bool(m3.group(1))))
        if c=='(': par+=1
        elif c==')': par-=1
        elif c=='{': depth+=1
        elif c=='}':
            depth-=1
        i+=1
    return props,funs,classes
props,funs,classes=scan('feature/src/main/java/com/rabie/tv2/features/main/MainActivity.kt')
cat={'lateinit':[], 'delegated':[], 'accessor':[], 'backing':[]}
vol=0
for name,mods,tail,nxt in props:
    if 'lateinit' in mods: cat['lateinit'].append(name)
    elif re.search(r'\b'+name+r'\s*(:[^=]*)?\s+by\s',tail): cat['delegated'].append(name)
    elif re.search(r'^\s*(get|set)\s*\(',nxt) or re.search(r'\)\s*:\s*[\w<>?, ]+\s*get\(',tail) or re.search(r'\b'+name+r'\s*(:[^=]*)?\s+get\(',tail): cat['accessor'].append(name)
    else: cat['backing'].append(name)
    if 'Volatile' in mods: vol+=1
print('depth-1 properties total:',len(props))
for k,v in cat.items(): print(f'  {k}: {len(v)}')
print('  @Volatile:',vol)
print('member funs (depth 1):',len(funs),'| nested types:',classes)

# readiness checks
files=glob.glob(str(ROOT / 'app/src/main/java/**/*.kt'),recursive=True)
li=set(cat['lateinit'])
chk=0;checked=set()
for f in files:
    t=open(f,encoding='utf-8').read()
    for m in re.finditer(r'::(\w+)\.isInitialized',t):
        chk+=1; checked.add(m.group(1))
print('::x.isInitialized checks in app:',chk,'| on MainActivity lateinit props:',len(checked&li))
