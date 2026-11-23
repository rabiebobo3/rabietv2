from pathlib import Path
import xml.etree.ElementTree as E, json,shutil
from PIL import Image
b=Path('/home/user');p=b/'tv2-design152';res=p/'app/src/main/res';d=res/'drawable';nd=res/'drawable-nodpi';A='{http://schemas.android.com/apk/res/android}';P='{http://schemas.android.com/apk/res-auto}';E.register_namespace('android',A[1:-1]);E.register_namespace('app',P[1:-1])
# Shared native drawables: rich navy surfaces, subtle bevel, strong gold focus.
def shape(c1='#122A53',c2='#050E22',stroke='#526B92',width='1',radius='18'):
 return f'<shape xmlns:android="http://schemas.android.com/apk/res/android"><gradient android:angle="270" android:startColor="{c1}" android:centerColor="#0A1935" android:endColor="{c2}"/><corners android:radius="{radius}dp"/><stroke android:width="{width}dp" android:color="{stroke}"/></shape>'
normal=shape();focus=shape('#244B83','#091A3B','#FFE29A','3');selected=shape('#17345D','#07152E','#D2AC58','1')
selector='<selector xmlns:android="http://schemas.android.com/apk/res/android"><item android:state_focused="true">'+focus+'</item><item android:state_pressed="true">'+focus+'</item><item android:state_selected="true">'+selected+'</item><item>'+normal+'</item></selector>'
# Strip redundant xmlns on inline children, XML compiler accepts namespace on root.
selector=selector.replace(' xmlns:android="http://schemas.android.com/apk/res/android"','',selector.count(' xmlns:android="http://schemas.android.com/apk/res/android"')-1) if False else selector
for name in ['bg_home_card','bg_row_card','focus_highlight','pill_top','bg_home_pill','bg_home_navy_btn','bg_pill_dark','tab_button_style','round_btn','ctrl_btn','premium_tile152']:(d/(name+'.xml')).write_text(selector)
for name in ['bg_card_crystal','bg_navy_panel','bg_prayer_card','bg_loading_card','bg_crystal_black_main','side_panel_bg','vod_bar_bg']:(d/(name+'.xml')).write_text(shape())
for name in ['bg_dialog_gold','premium_card152','hero_frame']:(d/(name+'.xml')).write_text(shape('#102956','#030C20','#D8B965','2','22'))
(d/'bg_search_crystal.xml').write_text(selector)
(d/'premium_background152.xml').write_text('<bitmap xmlns:android="http://schemas.android.com/apk/res/android" android:src="@drawable/premium_wallpaper152" android:gravity="fill"/>')
# Keep default background IDs and chooser/custom-background behavior, replace only bundled defaults.
im=Image.open(nd/'premium_wallpaper152.jpg').convert('RGB');im.thumbnail((1920,1080));im.save(nd/'premium_wallpaper152.jpg',quality=87,optimize=True)
for target in [nd/'bg_pack_1.jpg',d/'bg_home_photo.jpg']:im.save(target,quality=87,optimize=True)
# Brand asset supplied by approved concept, controls remain native.
im=Image.open(b/'design-preview/premium-home-final.png');w,h=im.size
im.crop((int(w*.037),int(h*.03),int(w*.385),int(h*.19))).save(nd/'premium_wordmark152.webp','WEBP',quality=92)
# Category artwork, no new function. Extract only illustrative icon area from approved concept.
for name,rect in {'live':(.15,.26,.29,.44),'movies':(.42,.265,.535,.47),'series':(.755,.27,.94,.43)}.items():
 im.crop(tuple(int(v*(w if i%2==0 else h)) for i,v in enumerate(rect))).save(nd/('premium_'+name+'152.webp'),'WEBP',quality=90)
# Palette/style every existing XML screen while preserving functional IDs.
for file in (res/'layout').glob('*.xml'):
 t=E.parse(file)
 for e in t.iter():
  for k,v in list(e.attrib.items()):
   if k in (A+'textColor',A+'textColorHint'):
    if v.upper() in ['#E8D89A','#E9BE5A','#8E9BB0','#6B7A94']:e.set(k,'#D1DAE9')
   if k==A+'background' and v in ['#06080F','#05070E','#111625','#12121E']:e.set(k,'#050D20')
   if k==P+'cardElevation':e.set(k,'2dp')
   if k==P+'cardCornerRadius':e.set(k,'16dp')
  if e.get(A+'text')=='Gold Home UI • V100 • Phone & TV':e.set(A+'text','RABIE PRO • Premium')
 E.indent(t,space='  ');t.write(file,encoding='utf-8',xml_declaration=True)
# Home: real three featured tiles matching selected concept. Retain all original IDs/types.
f=res/'layout/activity_home.xml';t=E.parse(f);r=t.getroot();outer=r.find('LinearLayout');header=outer[0];hero=outer[1];rows=outer[2];bottom=outer[3]
# Long header controls remain reachable on small phones instead of clipping.
outer.remove(header);hs=E.Element('HorizontalScrollView',{A+'layout_width':'match_parent',A+'layout_height':'52dp',A+'scrollbars':'none',A+'fillViewport':'true'});header.set(A+'layout_width','wrap_content');hs.append(header);outer.insert(0,hs)
logo=next(x for x in header.iter() if x.get(A+'id')=='@+id/img_home_logo');logo.set(A+'src','@drawable/premium_wordmark152');logo.set(A+'layout_width','164dp')
get=lambda id:next(x for x in r.iter() if x.get(A+'id')=='@+id/'+id)
live=get('btn_home_live');movies=get('btn_home_movies');series=get('btn_home_series')
for parent in r.iter():
 for x in [live,movies,series]:
  if x in list(parent):parent.remove(x)
features=E.Element('LinearLayout',{A+'layout_width':'match_parent',A+'layout_height':'0dp',A+'layout_weight':'3',A+'orientation':'horizontal',A+'paddingTop':'8dp',A+'paddingBottom':'8dp'})
for element,label,art,subtitle in [(live,'القنوات','live','قنواتك المباشرة'),(movies,'الأفلام','movies','أفلامك المفضلة'),(series,'المسلسلات','series','مسلسلات وحلقات')]:
 id=element.get(A+'id');element.clear();element.attrib.update({A+'id':id,A+'layout_width':'0dp',A+'layout_height':'match_parent',A+'layout_weight':'1',A+'orientation':'vertical',A+'gravity':'center',A+'padding':'10dp',A+'layout_marginHorizontal':'5dp',A+'background':'@drawable/premium_tile152',A+'focusable':'true',A+'clickable':'true'})
 E.SubElement(element,'ImageView',{A+'layout_width':'match_parent',A+'layout_height':'0dp',A+'layout_weight':'1',A+'src':'@drawable/premium_'+art+'152',A+'scaleType':'fitCenter',A+'contentDescription':label})
 E.SubElement(element,'TextView',{A+'layout_width':'wrap_content',A+'layout_height':'wrap_content',A+'text':label,A+'textSize':'23sp',A+'textColor':'#F9F5E9',A+'textStyle':'bold',A+'gravity':'center'})
 E.SubElement(element,'TextView',{A+'layout_width':'wrap_content',A+'layout_height':'wrap_content',A+'text':subtitle,A+'textSize':'11sp',A+'textColor':'#D1DAE9',A+'gravity':'center'})
 features.append(element)
outer.remove(hero);outer.insert(1,features)
# Keep bound decorative IDs for existing tick/background code, no hidden action controls.
img=get('img_hero') if False else next(x for x in hero.iter() if x.get(A+'id')=='@+id/img_hero');img.set(A+'layout_width','1dp');img.set(A+'layout_height','1dp');img.set(A+'visibility','gone');r.append(img)
sub=next(x for x in hero.iter() if x.get(A+'id')=='@+id/txt_hero_sub');sub.set(A+'textSize','11sp');sub.set(A+'layout_height','wrap_content');sub.set(A+'layout_width','match_parent');sub.set(A+'gravity','center');outer.insert(2,sub)
rows.set(A+'layout_weight','1.4');bottom.set(A+'layout_weight','0');bottom.set(A+'layout_height','54dp')
for item in bottom:
 item.set(A+'background','@drawable/premium_tile152')
 for x in item.iter('ImageView'):x.set(A+'layout_width','22dp');x.set(A+'layout_height','22dp')
 for x in item.iter('TextView'):x.set(A+'textSize','14sp')
# Main offline button is TextView, retain its exact type.
E.indent(t,space='  ');t.write(f,encoding='utf-8',xml_declaration=True)
# Login input hints/eye access, card layout stays keyboard-scrollable.
f=res/'layout/activity_login.xml';t=E.parse(f);r=t.getroot()
for x in r.iter('ImageView'):
 if x.get(A+'src')=='@drawable/premium_login_brand152':x.set(A+'layout_height','120dp')
for x in r.iter():
 if x.get(A+'id')=='@+id/edt_login_user':x.set(A+'inputType','text');x.set(A+'textDirection','locale')
 if x.get(A+'id')=='@+id/btn_eye':x.set(A+'contentDescription','إظهار أو إخفاء كلمة المرور')
 if x.get(A+'id')=='@+id/btn_offline_entry150':x.set(A+'text','↓  تنزيلاتي');x.set(A+'background','@drawable/premium_tile152')
E.indent(t,space='  ');t.write(f,encoding='utf-8',xml_declaration=True)
# Shared themes cover builder dialogs, text fields, selections, and system chrome.
f=res/'values/themes.xml';t=E.parse(f)
for style in t.getroot().findall('style'):
 existing={x.get('name'):x for x in style}
 vals={'android:textColorPrimary':'#F8F4E9','android:textColorSecondary':'#C4CEE1','android:fontFamily':'sans','android:windowLightStatusBar':'false','android:statusBarColor':'#030B1B','android:navigationBarColor':'#030B1B','android:colorEdgeEffect':'#D8B965','android:windowBackground':'@drawable/premium_background152' if style.get('name')=='RabieGoldTheme' else '@drawable/bg_dialog_gold'}
 for k,v in vals.items():
  node=existing.get(k)
  if node is None:node=E.SubElement(style,'item',{'name':k})
  node.text=v
E.indent(t,space='  ');t.write(f,encoding='utf-8',xml_declaration=True)
# Increment local trial version only; no remote publication.
f=p/'app/build.gradle';s=f.read_text().replace('versionCode 151; versionName "6.9-live-recovery-refresh-trial"','versionCode 152; versionName "7.0-premium-design-trial1"');f.write_text(s)
# Verify each resource's original functional IDs survives (home has intentional reparenting only).
def ids(file):return {x.get(A+'id') for x in E.parse(file).iter() if x.get(A+'id')}
for file in (b/'tv2-live151/app/src/main/res/layout').glob('*.xml'):
 assert ids(file)<=ids(res/'layout'/file.name),(file.name,ids(file)-ids(res/'layout'/file.name))
for f in res.rglob('*.xml'):E.parse(f)
print('Resources updated. All original XML IDs retained.')
