# تشغيل: من جذر المصدر  python3 tools/media3_order.py > docs/architecture/playback/MEDIA3-ORDER.md
# يسرد مواضع عمليات Media3 الدورية في كل ملف بترتيب ظهورها في المصدر (وليس بترتيب التنفيذ الفعلي).
import re,glob,os
root='app/src/main/java/com/rabie/tv2'
pats=[('build','ExoPlayer.Builder'),('setMediaItem','setMediaItem('),('setMediaSource','setMediaSource('),('prepare','.prepare()'),('play','.play()'),('pause','.pause()'),('stop','.stop()'),('release','.release()'),('clearMediaItems','clearMediaItems('),('setPlayWhenReady','setPlayWhenReady('),('seekTo','.seekTo('),('addListener','addListener('),('removeListener','removeListener('),('setPlayer','.player = '),('setVideoSurface','setVideoSurface')]
print('# ترتيب عمليات Media3 في المصدر (مولَّد آليًا)\n\nمولَّد بـ `tools/media3_order.py`. الأرقام أرقام أسطر في ملفاتها، بترتيب الظهور، وليست ترتيب التنفيذ الفعلي. اعتمد عليه نقطة بداية لتوثيق كل مسار قبل أي تغيير.\n')
rows=[]
for f in sorted(glob.glob(root+'/**/*.kt',recursive=True)):
    lines=open(f,encoding='utf-8').read().split('\n'); hits=[]
    for i,l in enumerate(lines,1):
        for name,p in pats:
            if p in l and not l.lstrip().startswith('//'): hits.append((i,name))
    if hits and 'media3' in open(f,encoding='utf-8').read() or hits and any(h[1] in ('build','setMediaItem','prepare') for h in hits):
        rows.append((os.path.relpath(f,root),hits))
for rel,h in rows:
    print(f'## `{rel}`')
    print(' → '.join(f'{n}@{i}' for i,n in h[:60])+(' …' if len(h)>60 else '')); print()
