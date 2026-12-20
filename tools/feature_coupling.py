# تشغيل: من جذر المصدر  python3 tools/feature_coupling.py
# تقدير استدعاءات بين الميزات داخل موديول app: يطابق أسماء دوال الامتداد على MainActivity (فريدة، طولها >= 6).
# هذا ليس رسم اعتماد Gradle، وهو تقريبي (مطابقة أسماء لا حلّ رمزي للمترجم).
import re,glob,os,collections
root='app/src/main/java/com/rabie/tv2'
files=[f for f in glob.glob(root+'/**/*',recursive=True) if f.endswith(('.kt','.java'))]
feat=lambda f:(lambda p:'features/'+p[1] if p[0]=='features' else p[0])(os.path.relpath(f,root).split('/'))
src={f:open(f,encoding='utf-8').read() for f in files}
owner=collections.defaultdict(set)
for f,s in src.items():
    for m in re.finditer(r'fun\s+MainActivity\.(\w+)\s*\(',s): owner[m.group(1)].add(feat(f))
names={n for n,o in owner.items() if len(o)==1 and len(n)>=6}
edges=collections.Counter()
for f,s in src.items():
    for n in set(re.findall(r'\b(\w{6,})\s*\(',s))&names:
        o=next(iter(owner[n]))
        if o!=feat(f): edges[(feat(f),o)]+=1
print('extension functions (unique names >=6):',len(names))
for (a,b),c in edges.most_common(12): print(f'{a} -> {b}: {c}')
pairs=sorted(((a,b,edges[(a,b)],edges[(b,a)]) for a in {x for x,_ in edges} for b in {y for _,y in edges} if a<b and edges[(a,b)] and edges[(b,a)]),key=lambda t:-(t[2]+t[3]))
print('mutual pairs:',len(pairs))
for a,b,x,y in pairs[:10]: print(f'  {a} <-> {b}: {x}/{y}')
