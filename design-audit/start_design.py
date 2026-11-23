from pathlib import Path
import hashlib,json,xml.etree.ElementTree as ET
base=Path('/home/user');old=base/'tv2-live151';new=base/'tv2-design152';res=new/'app/src/main/res';d=res/'drawable'
manifest={str(p.relative_to(old)):hashlib.sha256(p.read_bytes()).hexdigest() for p in old.rglob('*') if p.is_file()}
(base/'redesign-audit/baseline151-sha256.json').write_text(json.dumps(manifest,indent=2))
(d/'premium_background152.xml').write_text('''<layer-list xmlns:android="http://schemas.android.com/apk/res/android">
<item><shape><gradient android:angle="315" android:startColor="#020817" android:centerColor="#071A3C" android:endColor="#020713"/></shape></item>
<item android:top="0dp" android:right="260dp" android:bottom="420dp"><shape><gradient android:angle="315" android:startColor="#224F9B" android:endColor="#0005142D"/><corners android:bottomRightRadius="160dp"/></shape></item>
</layer-list>''')
def shape(c1,c2,stroke,radius=18,width=1):
 return f'<shape xmlns:android="http://schemas.android.com/apk/res/android"><gradient android:angle="270" android:startColor="{c1}" android:endColor="{c2}"/><corners android:radius="{radius}dp"/><stroke android:width="{width}dp" android:color="{stroke}"/></shape>'
for name,args in {'premium_card152':('#122A56','#040D22','#D7B45C',24,2),'premium_input152':('#071C40','#040C20','#4C6FAE',14,1),'premium_focus152':('#183B72','#0A1A36','#FFE49A',14,3),'premium_gold152':('#FFE59C','#AB741C','#F9D77C',24,1)}.items():
 (d/(name+'.xml')).write_text(shape(*args))
(d/'premium_input_states152.xml').write_text('''<selector xmlns:android="http://schemas.android.com/apk/res/android"><item android:state_focused="true" android:drawable="@drawable/premium_focus152"/><item android:drawable="@drawable/premium_input152"/></selector>''')
(d/'premium_button_states152.xml').write_text('''<selector xmlns:android="http://schemas.android.com/apk/res/android"><item android:state_focused="true" android:drawable="@drawable/premium_focus152"/><item android:state_pressed="true" android:drawable="@drawable/premium_focus152"/><item android:drawable="@drawable/premium_gold152"/></selector>''')
(res/'color').mkdir(exist_ok=True)
(res/'color/premium_button_text152.xml').write_text('''<selector xmlns:android="http://schemas.android.com/apk/res/android"><item android:state_focused="true" android:color="#FFF0BB"/><item android:state_pressed="true" android:color="#FFF0BB"/><item android:color="#071126"/></selector>''')
# Reuse a cropped brand illustration from the user's approved concept, never flatten actual controls.
from PIL import Image
im=Image.open(base/'design-preview/login-navy-gold-new.png');w,h=im.size
im.crop((int(w*.24),int(h*.126),int(w*.75),int(h*.29))).save(res/'drawable-nodpi/premium_login_brand152.webp','WEBP',quality=92)
A='{http://schemas.android.com/apk/res/android}';ET.register_namespace('android',A[1:-1])
p=res/'layout/activity_login.xml';tree=ET.parse(p);root=tree.getroot()
root.find('ImageView').set(A+'src','@drawable/premium_background152')
scroll=root.find('ScrollView');outer=scroll.find('LinearLayout');card=outer.find('LinearLayout');body=card.find('LinearLayout')
card.remove(card.find('TextView')) # old flat yellow ribbon
body.remove(body.find('FrameLayout')) # obsolete circular R badge
brand=ET.Element('ImageView',{A+'layout_width':'240dp',A+'layout_height':'128dp',A+'layout_gravity':'center_horizontal',A+'src':'@drawable/premium_login_brand152',A+'scaleType':'fitCenter',A+'contentDescription':'RABIE PRO'})
outer.insert(0,brand)
card.set(A+'background','@drawable/premium_card152')
for e in root.iter():
 for k,v in list(e.attrib.items()):
  if v=='#8E9BB0':e.set(k,'#CDD6E8')
  if v=='#6B7A94':e.set(k,'#B8C5DE')
  if v=='@drawable/bg_login_input':e.set(k,'@drawable/premium_input_states152')
  if v=='@drawable/bg_home_gold_btn':e.set(k,'@drawable/premium_button_states152')
  if k==A+'hint':e.set(k,v.replace('👤 ','').replace('🔒 ',''))
login=next(e for e in root.iter() if e.get(A+'id')=='@+id/btn_login');login.set(A+'text','تسجيل الدخول');login.set(A+'textColor','@color/premium_button_text152')
# Password field remains transparent in its existing wrapper; add independent focus indication.
password=next(e for e in root.iter() if e.get(A+'id')=='@+id/edt_login_pass');password.set(A+'background','@drawable/premium_input_states152')
texts=body.findall('TextView');texts[0].set(A+'text','مرحباً بك');texts[0].set(A+'textSize','28sp');texts[0].set(A+'textColor','#F5D480');texts[0].set(A+'textStyle','bold')
body.remove(texts[1]) # duplicate brand already rendered above
outer.remove(outer.findall('TextView')[-1]) # old Gold Edition footer
ET.indent(tree,space='  ');tree.write(p,encoding='utf-8',xml_declaration=True)
# Verify functional IDs preserved and exactly two credential inputs remain.
a=ET.parse(old/'app/src/main/res/layout/activity_login.xml');ids=lambda t:{e.get(A+'id') for e in t.iter() if e.get(A+'id')}
assert ids(a)==ids(tree)
assert len(list(root.iter('EditText')))==2
java=lambda b:{str(p.relative_to(b)):hashlib.sha256(p.read_bytes()).hexdigest() for p in b.rglob('*.java')}
assert java(old)==java(new)
for x in res.rglob('*.xml'):ET.parse(x)
report={'baseline':'tv2-live151','working_copy':'tv2-design152','java_unchanged':True,'login_ids_preserved':True,'credential_fields':2,'xml_well_formed':True,'build_run':False,'published':False,'status':'foundation and first login resource pass only; all-screen rollout pending'}
(base/'redesign-audit/first-pass-verification.json').write_text(json.dumps(report,indent=2));print(json.dumps(report,indent=2))
