from pathlib import Path
import zipfile, json, hashlib, re
r=Path(__file__).resolve().parent;root=r/'source'
with zipfile.ZipFile(r/'baseline191.zip') as z:
 base={n[7:]:z.read(n) for n in z.namelist() if n.startswith('source/')}
current={str(p.relative_to(root)):p.read_bytes() for p in root.rglob('*') if p.is_file() and not set(p.relative_to(root).parts)&{'build','.gradle'} and p.name!='local.properties'}
transaction=json.loads((r/'refresh-transaction191-proof.json').read_text())
for kind,path in transaction['paths'].items():
 assert current[path].decode()==transaction[kind+'_after'],kind
 current[path]=transaction[kind+'_before'].encode()
assert transaction['refresh_before'].replace(transaction['old'],transaction['new'],1).replace(transaction['line'],transaction['newline'],1)==transaction['refresh_after']
assert transaction['domain_before'].replace('    /** Capture shallow catalogue copies',transaction['method']+'    /** Capture shallow catalogue copies',1)==transaction['domain_after']
assert transaction['test_before'].replace(transaction['marker'],transaction['test']+transaction['marker'],1)==transaction['test_after']
sessionrollback=json.loads((r/'session-rollback191-proof.json').read_text())
refreshsnapshot=json.loads((r/'refresh-snapshot191-proof.json').read_text())
refreshowner=json.loads((r/'refresh-owner191-proof.json').read_text())
refreshActivityPath191='app/src/main/java/com/rabie/tv2/features/main/MainActivity.kt'
refreshPath191='app/src/main/java/com/rabie/tv2/features/catalogue/MainRefresh.kt'
assert current[refreshActivityPath191].decode()==refreshowner['activity_after']
assert refreshowner['activity_before'].replace(refreshowner['panel'],refreshowner['panelnew'],1).replace(refreshowner['fields'],refreshowner['fieldsnew'],1)==refreshowner['activity_after']
assert current[refreshPath191].decode()==sessionrollback['refresh_after']
assert sessionrollback['refresh_before']==refreshsnapshot['refresh_after']
assert sessionrollback['refresh_before'].replace(sessionrollback['capture'],sessionrollback['capture_new'],1).replace(sessionrollback['restore'],sessionrollback['restore_new'],1)==sessionrollback['refresh_after']
assert refreshsnapshot['refresh_before']==refreshowner['refresh_after']
assert refreshsnapshot['refresh_before'].replace(refreshsnapshot['helper'],'',1).replace(refreshsnapshot['capture'],refreshsnapshot['capture_new'],1).replace(refreshsnapshot['restore'],refreshsnapshot['restore_new'],1)==refreshsnapshot['refresh_after']
expected=refreshowner['refresh_before'].replace(refreshowner['old'],refreshowner['new'],1).replace(refreshowner['valid'],refreshowner['validnew'],1).replace(refreshowner['part'],refreshowner['partnew'],1)
for old,new in refreshowner['direct'].items():expected=re.sub(r'\b'+old+r'\b',new,expected)
assert expected==refreshowner['refresh_after']
assert current[refreshowner['domainpath']].decode()==refreshsnapshot['domain_after']
assert refreshsnapshot['domain_before']==refreshowner['code']
assert current[refreshowner['testpath']].decode()==refreshsnapshot['test_after']
assert refreshsnapshot['test_before']==refreshowner['test']
assert refreshsnapshot['test_before'].replace('    @Test fun defaults',refreshsnapshot['test']+'    @Test fun defaults',1)==refreshsnapshot['test_after']
# Actual files fully proved above; historical before-view retains all prior exact-copy guards.
current[refreshActivityPath191]=refreshowner['activity_before'].encode()
current[refreshPath191]=refreshowner['refresh_before'].encode()
cachelife=json.loads((r/'cache-lifecycle191-proof.json').read_text())
cachesave=json.loads((r/'cache-save191-proof.json').read_text())
savedomain='domain/src/main/kotlin/com/rabie/tv2/domain/catalogue/SmartCacheRepository.kt'
cacherestore=json.loads((r/'cache-restoration191-proof.json').read_text())
cacheapp=cacherestore['app_path']
cachedomain='domain/src/main/kotlin/com/rabie/tv2/domain/catalogue/SmartCacheCodec.kt'
cachetest='app/src/test/java/com/rabie/tv2/SmartCacheRepositoryTest.kt'
headerowner=json.loads((r/'request-headers-owner191-proof.json').read_text())
bootstrapprepare=json.loads((r/'bootstrap-preparation191-proof.json').read_text())
def bootstrapPrepareTests191(text):
 for old,new in bootstrapprepare['copies']:text=text.replace(old,new,1)
 return text
reconnectprepare=json.loads((r/'reconnect-preparation191-proof.json').read_text())
def reconnectPrepareTests191(text):
 for old,new in reconnectprepare['test_rules']:text=text.replace(old,new,1)
 return text
pipeline=json.loads((r/'session-pipeline191-proof.json').read_text())
def pipelineCopies191(text):
 for old,new in pipeline['copies']:text=text.replace(old,new,1)
 return text
profileretry=json.loads((r/'profile-retry191-proof.json').read_text())
def profileRetryCopies191(text):return text.replace(profileretry['prior_test'],profileretry['actual_test'],1)
scheduling=json.loads((r/'handshake-scheduling191-proof.json').read_text())
def schedulingCopies191(text):
 for old,new in scheduling['copies']:text=text.replace(old,new,1)
 return pipelineCopies191(text)
healthaliases=json.loads((r/'health-aliases191-proof.json').read_text())
def healthAliasesActivity191(text):
 for block in healthaliases['removed']:text=text.replace(block,'',1)
 return text
def healthAliasesRefresh191(text):
 for old,new in healthaliases['mapping'].items():text=re.sub(r'\b'+old+r'\b',new,text)
 return text
apialiases=json.loads((r/'api-aliases191-proof.json').read_text())
def apiAliasesActivity191(text):
 for block in apialiases['removed']:text=text.replace(block,'',1)
 return healthAliasesActivity191(text)
limitproof=json.loads((r/'retry-limit191-proof.json').read_text())
def limitActivity191(text):return apiAliasesActivity191(text.replace(limitproof['removed'],'',1))
def limitCopies191(text):return text.replace(limitproof['old'],limitproof['new'])
pendingdirect=json.loads((r/'pending-direct191-proof.json').read_text())
def pendingDirectActivity191(text):return limitActivity191(text.replace(pendingdirect['removed'],'',1))
def pendingDirectCopies191(text):return text.replace('override fun setPending(count: Int) { loadingCounter.set(count) }','override fun setPending(count: Int) { stalkerSessionState.pendingContent.set(count) }',1).replace('override fun decrementPending(): Int = loadingCounter.decrementAndGet()','override fun decrementPending(): Int = stalkerSessionState.pendingContent.decrementAndGet()',1)
pendingstate=json.loads((r/'pending-state191-proof.json').read_text())
def pendingState191(text):return pendingDirectActivity191(text.replace(pendingstate['old'],pendingstate['new'],1))
adaptercleanup=json.loads((r/'session-adapter-cleanup191-proof.json').read_text())
actualSession191=current['app/src/main/java/com/rabie/tv2/features/sources/MainStalkerSession.kt'].decode()
assert actualSession191==headerowner['session_after']
assert headerowner['session_before']==bootstrapprepare['session_after']
assert headerowner['session_before'].replace(headerowner['old'],headerowner['new'],1).replace('import java.util.HashMap\n','',1)==actualSession191
assert bootstrapprepare['session_before']==reconnectprepare['session_after']
assert bootstrapprepare['session_before'].replace(bootstrapprepare['old'],bootstrapprepare['new'],1)==headerowner['session_before']
assert reconnectprepare['session_before']==pipeline['session_after']
assert reconnectprepare['session_before'].replace(reconnectprepare['old'],reconnectprepare['new'],1)==bootstrapprepare['session_before']
assert pipeline['session_before']==profileretry['session_after']
assert pipeline['session_before'].replace(pipeline['old'],pipeline['new'],1)==reconnectprepare['session_before']
assert profileretry['session_before']==scheduling['session_after']
assert profileretry['session_before'].replace(profileretry['removed'],'',1)==pipeline['session_before']
assert scheduling['session_before']==limitproof['session_after']
expected=scheduling['session_before']
for old,new in scheduling['rules']:expected=expected.replace(old,new,1)
assert expected==profileretry['session_before']
assert limitproof['session_before']==pendingdirect['session_after']
assert limitCopies191(limitproof['session_before'])==scheduling['session_before']
assert pendingdirect['session_before']==adaptercleanup['after']
assert pendingdirect['session_before'].count('loadingCounter.')==2
assert pendingdirect['session_before'].replace('loadingCounter.','stalkerSessionState.pendingContent.')==limitproof['session_before']
current['app/src/main/java/com/rabie/tv2/features/sources/MainStalkerSession.kt']=adaptercleanup['before'].encode()

transportowner=json.loads((r/'transport-owner191-proof.json').read_text())
def transportOwner191(text):
 if transportowner['marker'] in text:
  if transportowner['method'] not in text:text=text.replace(transportowner['marker'],transportowner['method']+'\n'+transportowner['marker'],1)
 else:text=text.replace(transportowner['method'],'',1)
 return text
initialstate=json.loads((r/'initial-state191-proof.json').read_text())
def initialState191(text):return transportOwner191(text.replace(initialstate['old'],initialstate['new'],1))
retirement=json.loads((r/'source-retirement191-proof.json').read_text())
def retirement191(text):return initialState191(text.replace(retirement['old'],retirement['new'],1))
flowowner=json.loads((r/'session-flow-owner191-proof.json').read_text())
def flowOwner191(text):
 for old,new in flowowner['rules']:text=text.replace(old,new,1)
 return retirement191(text)
def flowOwnerTests191(text):return profileRetryCopies191(text.replace(flowowner['prior_test'],flowowner['actual_test'],1))
handshakeowner=json.loads((r/'handshake-owner191-proof.json').read_text())
def handshakeOwner191(text):return flowOwner191(text.replace(handshakeowner['old'],handshakeowner['new'],1))
def handshakeOwnerTests191(text):
 for old,new in handshakeowner['copies']:text=text.replace(old,new,1)
 return schedulingCopies191(limitCopies191(flowOwnerTests191(text)))
settingsowner=json.loads((r/'settings-owner191-proof.json').read_text())
def settingsOwner191(text):return handshakeOwner191(text.replace(settingsowner['old'],settingsowner['new'],1))
def settingsOwnerTests191(text):return handshakeOwnerTests191(text.replace(settingsowner['prior_actual'],settingsowner['actual'],1))
reconnectowner=json.loads((r/'reconnect-owner191-proof.json').read_text())
def reconnectOwner191(text):return settingsOwner191(text.replace(reconnectowner['old'],reconnectowner['new'],1))
acceptedapi=json.loads((r/'accepted-api191-proof.json').read_text())
def acceptedApi191(text):return reconnectOwner191(text.replace(acceptedapi['old'],acceptedapi['new'],1))
sourcestate=json.loads((r/'source-state191-proof.json').read_text())
def sourceState191(text):
 for old,new in sourcestate['resets']+sourcestate['rules']:text=text.replace(old,new,1)
 return pendingState191(acceptedApi191(text))
topupowner=json.loads((r/'topup-owner191-proof.json').read_text())
def topupOwner191(text):
 for name in ['topUp191','publishTopUp191']:text=text.replace('StalkerContentCoordinator.'+name,'StalkerReconnectTopUp.'+name)
 return sourceState191(text)
endpointrules=json.loads((r/'endpoint-rules191-proof.json').read_text())
def endpointRuleCopies191(text):
 for name in ['cleanPortalPath191','formatMac191']:text=text.replace('com.rabie.tv2.domain.sources.StalkerSessionCoordinator.'+name,'com.rabie.tv2.domain.sources.StalkerPortalEndpoint.'+name)
 return text
uriproof=json.loads((r/'uri-adapter191-proof.json').read_text())
def uri191(text):
 text=text.replace('prepare(portalUrl) '+uriproof['adapter'],'prepare(portalUrl, ::parseStalkerAddress191)',1).replace('prepareReconnect(u, mac, { server.url }, '+uriproof['adapter']+')','prepareReconnect(u, mac, { server.url }, ::parseStalkerAddress191)',1)
 if uriproof['method'] not in text and 'internal fun MainActivity.isStalkerServer' in text:text=text.replace('internal fun MainActivity.isStalkerServer',uriproof['method']+'internal fun MainActivity.isStalkerServer',1)
 return topupOwner191(text)
def uriTests191(text):return text.replace(uriproof['test_old'],'{ input -> adaptedPlatformAddress191(input, parse) }')
publishproof=json.loads((r/'reconnect-publish191-proof.json').read_text())
def publish191(text):return uri191(text.replace(publishproof['old'],publishproof['new'],1))
bootstrapflow=json.loads((r/'bootstrap-flow191-proof.json').read_text())
def bootstrapflow191(text):return publish191(text.replace(bootstrapflow['old'],bootstrapflow['new'],1))
reconnectaddress=json.loads((r/'reconnect-address191-proof.json').read_text())
def reconnectaddress191(text):return bootstrapflow191(text.replace(reconnectaddress['old'],reconnectaddress['new'],1))
addressproof=json.loads((r/'bootstrap-address191-proof.json').read_text())
def address191(text):return reconnectaddress191(text.replace(addressproof['old'],addressproof['new'],1))
reconnectstate=json.loads((r/'reconnect-state191-proof.json').read_text())
def reconnectstate191(text):return address191(text.replace(reconnectstate['old'],reconnectstate['new'],1))
gateproof=json.loads((r/'reconnect-gate191-proof.json').read_text())
def gate191(text):return reconnectstate191(text.replace(gateproof['before'],gateproof['after'],1))
endpointproof=json.loads((r/'session-endpoint191-proof.json').read_text())
def endpoint191(text):
 for old,new in endpointproof['rules']:text=text.replace(old,new,1)
 return gate191(text)
macproof=json.loads((r/'mac-format191-proof.json').read_text())
def mac191(text):
 for old,new in macproof['rules']:text=text.replace(old,new,1)
 return endpoint191(text)
pathproof=json.loads((r/'portal-path191-proof.json').read_text())
def path191(text):return mac191(text.replace(pathproof['old'],pathproof['new']))
headerproof=json.loads((r/'session-headers191-proof.json').read_text())
def headers191(text):
 for old,new in headerproof['rules']:text=text.replace(old,new,1)
 return path191(text)
settingspolicy=json.loads((r/'settings-policy191-proof.json').read_text())
def settings191(text):return headers191(text.replace(settingspolicy['before'],settingspolicy['after'],1))
profilepolicy=json.loads((r/'profile-policy191-proof.json').read_text())
def profile191(text):return settings191(text.replace(profilepolicy['before'],profilepolicy['after'],1))
handshakepolicy=json.loads((r/'handshake-policy191-proof.json').read_text())
policycopies=json.loads((r/'handshake-policy191-test-copy.json').read_text())
def policy191(text):return profile191(text.replace(handshakepolicy['before'],handshakepolicy['after'],1))
def policytests191(text):return settingsOwnerTests191(text.replace(policycopies['prior_wire'],policycopies['wire_actual'],1).replace(policycopies['prior_listener'],policycopies['listener_actual'],1).replace(profilepolicy['prior_test'],profilepolicy['actual_test'],1).replace(settingspolicy['prior_test'],settingspolicy['actual_test'],1))
sessionwire=json.loads((r/'session-transport191-proof.json').read_text())
def wire191(text):
 for v in sessionwire['functions'].values():text=text.replace(v['before'],v['after'],1)
 return text.replace(sessionwire['factory_before'],sessionwire['factory_after'],1)
tokendecoder=json.loads((r/'handshake-decoder191-proof.json').read_text())
def parsed191(text):
 return text.replace(tokendecoder['before'],tokendecoder['after'],1)
sessiontransitions=json.loads((r/'session-transitions191-proof.json').read_text())
def credentials191(text):
 for old,new in sessiontransitions['rules']:text=text.replace(old,new,1)
 return text
sessionstorage=json.loads((r/'session-storage191-proof.json').read_text())
def groupsession(text):
 for old,new in sessionstorage['blocks']:text=text.replace(old,new,1)
 return sourceState191(text)
topupproof=json.loads((r/'reconnect-topup191-proof.json').read_text())
contentproof=json.loads((r/'content-orchestration191-proof.json').read_text())
storageproof=json.loads((r/'page-storage-proof.json').read_text())
def storestate(text):
 for v in storageproof['entries'].values():
  text=text.replace(v['before'],v['after'],1)
  text=text.replace(v['before'].replace('MutableList<Ch>','MutableList<MainActivity.Ch>').replace('ArrayList<Ch>','ArrayList<MainActivity.Ch>'),v['after'],1)
 return text
direct=json.loads((r/'direct-page-state-proof.json').read_text())
def directstate(text):
 for old,new in direct['mapping'].items():text=re.sub(r'\b'+old+r'\b',new,text)
 return text
transitions=json.loads((r/'page-transitions-proof.json').read_text())
def transitionstate(text):
 for old,new in transitions['rules']:text=text.replace(old,new)
 return text
liveproof=json.loads((r/'live-decode191-proof.json').read_text())
coordinatorstate=json.loads((r/'page-coordinator-state-proof.json').read_text())
def directcoordinator(text):
 return policy191(wire191(parsed191(credentials191(storestate(text.replace(coordinatorstate['helper_before'],coordinatorstate['helper_after'],1).replace(liveproof['before'],liveproof['after'],1)).replace(contentproof['before'],contentproof['after'],1).replace(topupproof['before'],topupproof['after'],1)))))

changed=sorted(n for n in base.keys()&current.keys() if base[n]!=current[n]);added=sorted(current.keys()-base.keys());deleted=sorted(base.keys()-current.keys())
allowed={'app/src/main/java/com/rabie/tv2/features/catalogue/MainRefresh.kt','domain/src/test/kotlin/com/rabie/tv2/StalkerReconnectEndpointTest.kt','domain/src/main/kotlin/com/rabie/tv2/domain/sources/StalkerReconnectEndpoint.kt','domain/src/main/kotlin/com/rabie/tv2/domain/sources/StalkerReconnectTopUp.kt','domain/src/main/kotlin/com/rabie/tv2/domain/sources/StalkerPortalEndpoint.kt','domain/src/main/kotlin/com/rabie/tv2/domain/sources/StalkerSessionCoordinator.kt','app/src/test/java/com/rabie/tv2/StalkerSessionCoordinatorTest.kt','domain/src/main/kotlin/com/rabie/tv2/domain/sources/StalkerContentCoordinator.kt','data/src/main/java/com/rabie/tv2/data/sources/StalkerLiveRepository.kt','app/src/test/java/com/rabie/tv2/StalkerLiveRepositoryTest.kt','app/src/test/java/com/rabie/tv2/Evidence185RegressionTest.kt','data/src/main/java/com/rabie/tv2/data/sources/StalkerSeriesProcessor.kt','app/src/test/java/com/rabie/tv2/StalkerCategoryPagesTest.kt','app/src/main/java/com/rabie/tv2/features/sources/MainStalkerSession.kt','domain/src/main/kotlin/com/rabie/tv2/domain/catalogue/CataloguePageCoordinator.kt','app/src/main/java/com/rabie/tv2/features/main/MainActivity.kt','data/src/main/java/com/rabie/tv2/data/sources/StalkerPageRepository.kt','app/src/test/java/com/rabie/tv2/StalkerPageRepositoryTest.kt','data/src/main/java/com/rabie/tv2/data/sources/StalkerEpisodesRepository.kt','data/src/main/java/com/rabie/tv2/data/sources/VolleyStalkerTransport.kt','data/src/main/java/com/rabie/tv2/data/sources/StalkerSeriesTreeRepository.kt','app/src/test/java/com/rabie/tv2/StalkerTreeRequestsTest.kt','app/src/test/java/com/rabie/tv2/CataloguePageCoordinatorTest.kt','ARCHITECTURE.md','data/build.gradle','data/src/main/java/com/rabie/tv2/data/sources/StalkerCategoryRepository.kt','app/src/test/java/com/rabie/tv2/StalkerCategoryRepositoryTest.kt','data/src/main/java/com/rabie/tv2/data/sources/CatalogueReplySource.kt','app/src/main/java/com/rabie/tv2/features/sources/MainStalkerCatalogue.kt','app/src/main/java/com/rabie/tv2/features/sources/MainStalkerSeries.kt','app/src/test/java/com/rabie/tv2/StalkerExtractionTest.kt','app/src/test/java/com/rabie/tv2/StalkerSeriesProcessorTest.kt'}
allowed.update({cacheapp,cachedomain,cachetest,savedomain})
assert set(changed)<=allowed,changed
assert set(added)=={refreshowner['domainpath'],refreshowner['testpath']},added
assert not deleted,deleted
assert current['app/build.gradle']==base['app/build.gradle']
a=base['app/src/main/java/com/rabie/tv2/features/sources/MainStalkerCatalogue.kt'].decode();method=a[a.index('private object MacCatalogueJson148'):];method=method[method.index('fun elements('):method.rfind('}')].rstrip().replace('fun elements(','fun elements148(',1)
assert method in current['data/src/main/java/com/rabie/tv2/data/sources/CatalogueReplySource.kt'].decode()
# All non-refactored MAC series functions must stay byte-identical, including network callbacks.
path='app/src/main/java/com/rabie/tv2/features/sources/MainStalkerSeries.kt'
def functions(text):
 matches=list(re.finditer(r'^(?:internal|private) fun (?:MainActivity\.)?(\w+)\(',text,re.M))
 return {m.group(1):text[m.start():matches[i+1].start() if i+1<len(matches) else len(text)].strip() for i,m in enumerate(matches) if m.group().startswith('internal fun')}
oldf=functions(base[path].decode());newf=functions(current[path].decode())
assert oldf.keys()==newf.keys()
protected=[]
for name in oldf:
 if name not in {'extractStalkerArray','findOrCreateStalkerSeasonFolder','createStalkerEpisode','tryStalkerSeriesUrl','fetchStalkerEpisodesRequest','processStalkerSeriesItems','addStalkerEpisodesFromArray'}:
  # Ignore only the documentation comment inserted by the previous increment.
  clean=lambda body: re.sub(r'/\*\* Response parsing belongs to data; keep the191 call contract and exact decoder\. \*/|/\*\* Preserve episode-specific191 headers; do not reuse the lighter category header policy\. \*/','',body).strip()
  assert clean(oldf[name])==clean(newf[name]),name
  protected.append(name)
# For the three index callbacks, only decoding may change. Everything around it is exact191.
catpath='app/src/main/java/com/rabie/tv2/features/sources/MainStalkerCatalogue.kt'
protected_categories=[]
transportproof=json.loads((r/'transport-relocation-proof.json').read_text())
for name in ['fetchStalkerGenres','loadStalkerMovieCategories','loadStalkerSeriesCategories']:
 before=re.search(r'^internal fun MainActivity\.'+name+r'.*$',base[catpath].decode(),re.M).group()
 after=transportproof[name]['before']
 def network_skeleton(text):
  start=text.index('response ->')+len('response ->')
  end=text.index('onComplete.run();',start)
  return text[:start]+text[end:]
 assert network_skeleton(before)==network_skeleton(after),name
 protected_categories.append(name)
# Paging adapter uses the same191 mutable fields; test copy must equal actual production text.
cat=current[catpath].decode()
test=current['app/src/test/java/com/rabie/tv2/CataloguePageCoordinatorTest.kt'].decode()
pageproof=json.loads((r/'page-orchestration-proof.json').read_text())
for name,v in pageproof.items():
 assert v['baseline_body'] in base[catpath].decode(), name
 assert v['delegate'] in cat, name
 assert v['delegate'].replace('MainActivity.','PageScreen191.') in test, name
helper=cat[cat.index('private fun MainActivity.legacyCategoryPages191('):].split('/** One existing data transport',1)[0].strip()
assert helper.replace('MainActivity.','PageScreen191.') in test
unchanged_category_functions=[]
exempt=set(protected_categories)|set(pageproof)|set(transportproof)|{'fetchStalkerLive'}
for match in re.finditer(r'^internal fun MainActivity\.(\w+)\(.*$',base[catpath].decode(),re.M):
 name=match.group(1)
 if name not in exempt:
  assert transitionstate(directstate(match.group())) in cat,name
  unchanged_category_functions.append(name)
# Prove exact callback bodies/URL expressions across the plumbing-only transport extraction.
for name,v in transportproof.items():
 before=v['before'];after=v['after']
 mapping=json.loads((r/'page-entry-mapping-proof.json').read_text())
 responseproof=json.loads((r/'page-response-proof.json').read_text())
 assert storestate(transitionstate(directstate(responseproof[name]['after'] if name in responseproof else after))) in cat,name
 if name in mapping:assert mapping[name]['before']==after
 start='var req: StringRequest = object : StringRequest(Request.Method.GET, url, Response.Listener<String> { response -> '
 middle='}, Response.ErrorListener { error -> '
 end='}) {override fun getHeaders()'
 a=before.index(start);b=before.index(middle,a);c=before.index(end,b)
 reconstructed=before[:a]+'legacyStalkerText191().get(url, success@{ response -> '+before[a+len(start):b].replace('return@Listener','return@success')+'}, { error -> '+before[b+len(middle):c]+'}) }'
 assert reconstructed==after,name
 assert 'DefaultRetryPolicy(300000, 1, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT)' in before[c:]
 assert 'HashMap(stalkerHeaders); h.put(      "Cookie"      , stalkerCookie); return h;' in before[c:]
 if name in ['loadStalkerMoviesPage','loadStalkerSeriesPage']:assert before in base[catpath].decode()
 else:assert after.replace('MainActivity.','CategoryScreen191.') in current['app/src/test/java/com/rabie/tv2/StalkerCategoryRepositoryTest.kt'].decode()
wirepath='data/src/main/java/com/rabie/tv2/data/sources/VolleyStalkerTransport.kt'
assert current[wirepath].decode().split('    companion object {',1)[0]+'}\n'==base[wirepath].decode()
sessiontransport=current['app/src/main/java/com/rabie/tv2/features/sources/MainStalkerSession.kt'].decode()
assert 'requestQueue, REQUEST_TAG, timeoutMillis,' in sessiontransport[sessiontransport.index('internal fun MainActivity.legacyStalkerText191('):]
assert 'legacyStalkerText191(timeoutMillis: Int = 300000)' in sessiontransport
assert 'headers = { HashMap(stalkerHeaders).also { it["Cookie"] = stalkerCookie } }' in sessiontransport
# Window/page settings remain the191 defaults with no production assignments elsewhere.
assert current['app/src/main/java/com/rabie/tv2/features/main/MainStatics.kt']==base['app/src/main/java/com/rabie/tv2/features/main/MainStatics.kt']
# Series candidate traversal uses a single-response repository, never implicit ordered pages.
seriesproof=json.loads((r/'series-tree-relocation-proof.json').read_text())
assert seriesproof['baseline_function'] in base[path].decode()
assert seriesproof['adapter'] in current[path].decode()
repopath='data/src/main/java/com/rabie/tv2/data/sources/StalkerSeriesTreeRepository.kt'
assert seriesproof['repository_before']==base[repopath].decode()
assert seriesproof['repository_after']==current[repopath].decode()
assert 'StalkerOrderedPagesTransport' not in current[repopath].decode()
assert 'transport.get(candidates[index]' in current[repopath].decode()
assert 'StalkerSeriesTreeRepository(transport)' in current[path].decode()
assert 'legacyStalkerText191().get(url, onSuccess, onError)' in seriesproof['adapter']
copyproof=json.loads((r/'series-tree-test-copy.json').read_text())
treeTest=current['app/src/test/java/com/rabie/tv2/StalkerTreeRequestsTest.kt'].decode()
assert copyproof['frozen_test_adapter'] in treeTest
assert copyproof['current_test_adapter'] in treeTest
expected=seriesproof['adapter'].replace('MainActivity.','TreeScreen191.').replace('Toast.makeText(this, "❌ لم يتم العثور على مواسم", Toast.LENGTH_SHORT).show()','events.add("exhausted")')
assert expected==copyproof['current_test_adapter']
# Episode sender extraction preserves callbacks and its DISTINCT header policy.
episode=json.loads((r/'episode-transport-proof.json').read_text())
assert episode['before'] in base[path].decode()
decoder=json.loads((r/'episode-decoder-proof.json').read_text())
assert episode['after']==decoder['before']
rows=json.loads((r/'episode-rows-proof.json').read_text())
assert decoder['after']==rows['before']
traversal=json.loads((r/'episode-traversal-proof.json').read_text())
assert traversal['before']==rows['after']
assert traversal['after'] in current[path].decode()
start='var request: StringRequest = object : StringRequest(Request.Method.GET, url, Response.Listener<String> { response -> '
mid='}, Response.ErrorListener { error -> '
end='}) {override fun getHeaders()'
old=episode['before'];a=old.index(start);b=old.index(mid,a);c=old.index(end,b)
expected=old[:a]+'legacyEpisodeText191().get(url!!, success@{ response -> '+old[a+len(start):b].replace('return@Listener','return@success')+'}, { error -> '+old[b+len(mid):c]+'}) }'
assert expected==episode['after']
assert episode['header_adapter'] in current[path].decode()
assert episode['data_header_method'] in current[wirepath].decode()
header_start=old.index('var headers: MutableMap<String, String> = HashMap(stalkerHeaders);')
header_end=old.index(' } }; request.setTag',header_start)
body=old[header_start:header_end]
for x,y in [('stalkerHeaders','baseHeaders'),('stalkerToken','token'),('stalkerCookie','cookie'),('stalkerBasePath','basePath')]:body=body.replace(x,y)
assert body in episode['data_header_method']
episodeTest=json.loads((r/'episode-test-copy.json').read_text())
expected=episode['after'].replace('MainActivity.','EpisodeScreen191.').replace('var episode: Ch = Ch();','var episode: MainActivity.Ch = MainActivity.Ch();').replace('MutableList<Ch>','MutableList<MainActivity.Ch>')
assert expected==episodeTest['adapter']
decoderTest=json.loads((r/'episode-decoder-test-copy.json').read_text())
rowsTest=json.loads((r/'episode-rows-test-copy.json').read_text())
assert traversal['test_adapter'] in treeTest
assert decoder['after'].replace('MainActivity.','EpisodeScreen191.').replace('var episode: Ch = Ch();','var episode: MainActivity.Ch = MainActivity.Ch();').replace('MutableList<Ch>','MutableList<MainActivity.Ch>')==decoderTest['adapter']
assert decoder['before'].replace(decoder['segment'],decoder['replacement'],1)==decoder['after']
fallback='fetchStalkerEpisodesRequest(urls, index + 1, seriesId, seasonId, parentFolderId, genre, cover, seasonName, onDone); return@success;'
assert decoder['segment'].replace(fallback,'return null;')+'return data;' in decoder['method']
assert decoderTest['frozen']==decoder['method'].replace('fun decodeSeasonRows191(', 'private fun frozenSeasonRows191(',1)
assert decoderTest['frozen'] in treeTest
eppath='data/src/main/java/com/rabie/tv2/data/sources/StalkerEpisodesRepository.kt'
assert current[eppath].decode().split('    companion object {',1)[0]+'}\n'==decoder['data_before']==base[eppath].decode()
assert decoder['method'] in current[eppath].decode()
assert episodeTest['headers'] in treeTest
assert episode['data_header_method'].replace('fun episodeHeaders191(', 'private fun frozenEpisodeHeaders191(',1)==episodeTest['headers']
assert rows['before'].replace(rows['segment'],rows['replacement'],1)==rows['after']
body=rows['segment']
for old,new in rows['changes']:
 assert old in body
 body=body.replace(old,new)
assert body+'return foundSeason;' in rows['method']
assert rows['method'] in current[eppath].decode()
assert rowsTest['adapter']==rows['after'].replace('MainActivity.','EpisodeScreen191.').replace('createEntry = { Ch() }','createEntry = { MainActivity.Ch() }').replace('MutableList<Ch>','MutableList<MainActivity.Ch>')
assert rows['segment'].replace('var episode: Ch = Ch();','var episode: MainActivity.Ch = MainActivity.Ch();')+'return foundSeason;' in rowsTest['frozen']
assert rowsTest['frozen'] in treeTest
assert traversal['method'] in current[eppath].decode()
assert traversal['test_adapter']==traversal['after'].replace('MainActivity.','EpisodeScreen191.').replace('createEntry = { Ch() }','createEntry = { MainActivity.Ch() }')
processor=rows['after'][rows['after'].index('var data: JSONArray?'):rows['after'].index('var checkEpisodes:')]
assert processor.replace(fallback,'return@process false;')==traversal['processor_segment']
assert traversal['processor_segment'] in traversal['after']
assert 'legacyEpisodeText191().get(url, onSuccess, onError)' in traversal['after']
assert 'val checkEpisodes = getEpisodesForParent(parentFolderId)' in traversal['after']
assert 'onLoaded = { finishEpisodesLoad(parentFolderId, onDone) }' in traversal['after']
assert 'onExhausted = { runOnUiThread(onDone) }' in traversal['after']
assert traversal['frozen_test_adapter']==traversal['before'].replace('MainActivity.','EpisodeScreen191.').replace('createEntry = { Ch() }','createEntry = { MainActivity.Ch() }').replace('MutableList<Ch>','MutableList<MainActivity.Ch>').replace('fetchStalkerEpisodesRequest','frozenEpisodeRequest191')
assert traversal['frozen_test_adapter'] in treeTest
mapping=json.loads((r/'page-entry-mapping-proof.json').read_text())
pagecopies=json.loads((r/'page-entry-test-copy.json').read_text())
pagepath='data/src/main/java/com/rabie/tv2/data/sources/StalkerPageRepository.kt'
assert base[pagepath].decode()==mapping['data_before']
assert current[pagepath].decode().split('    companion object {',1)[0]+'}\n'==mapping['data_before']
pageTest=current['app/src/test/java/com/rabie/tv2/StalkerPageRepositoryTest.kt'].decode()
def pageadapt(x):return x.replace('MainActivity.','PageEntryScreen191.').replace('var ch: Ch = Ch();','var ch: MainActivity.Ch = MainActivity.Ch();').replace('var sCh: Ch = Ch();','var sCh: MainActivity.Ch = MainActivity.Ch();').replace('var ch: Ch =','var ch: MainActivity.Ch =').replace('var sCh: Ch =','var sCh: MainActivity.Ch =').replace('{ Ch() }','{ MainActivity.Ch() }').replace('MutableList<Ch>','MutableList<MainActivity.Ch>').replace('ArrayList<Ch>','ArrayList<MainActivity.Ch>')
for name in ['loadStalkerMoviesPage','loadStalkerSeriesPage']:
 v=mapping[name]
 assert v['before'].replace(v['segment'],v['replacement'],1)==v['after']
 body=v['segment'].replace('var ch: Ch = Ch();','var ch: T = createEntry();').replace('var sCh: Ch = Ch();','var sCh: T = createEntry();')
 assert body+('return ch;' if name=='loadStalkerMoviesPage' else 'return sCh;') in v['method']
 assert v['method'] in current[pagepath].decode()
 assert pagecopies[name]['actual']==pageadapt(v['after'])
 assert pagecopies[name]['frozen']==pageadapt(v['before']).replace(name,'frozen'+name)
 assert storestate(transitionstate(directstate(responseproof[name]['test_adapter']))) in pageTest
 assert pagecopies[name]['frozen'] in pageTest
assert responseproof['method'] in current[pagepath].decode()
assert responseproof['data_before'].split('    companion object {',1)[0]+'}\n'==base[pagepath].decode()
for name,entry,letter in [('loadStalkerMoviesPage','ch','M'),('loadStalkerSeriesPage','sCh','S')]:
 v=responseproof[name]
 assert v['before']==mapping[name]['after']
 a=v['before'].index('var '+entry+': Ch');b=v['before'].index('added'+letter+'++;',a)
 expected=v['before'][a:b].replace('continue;','return@accept false;')+'return@accept true; }; false'
 assert expected==v['accept']
 assert v['accept'] in v['after']
 assert v['finish'] in v['after']
 pump='pumpStalkerMovies' if letter=='M' else 'pumpStalkerSeries'
 tail='stInFlight'+letter+'--; runOnUiThread({ ->  '+pump+'(categoryId, categoryName) });'
 assert v['finish']=='if (stop) stDone'+letter+' = true; '+tail
 assert v['before'].count(tail)==4
 assert 'if (added'+letter+' == 0 || items!!.length() < 14) stDone'+letter+' = true;' in v['before']
 assert storestate(transitionstate(directstate(v['after']))) in cat
 assert pageadapt(v['after'])==v['test_adapter']
 assert storestate(transitionstate(directstate(v['test_adapter']))) in pageTest
 assert v['before'].split('legacyStalkerText191().get(',1)[0]==v['after'].split('com.rabie.tv2.data.sources.StalkerPageRepository.loadPage191(',1)[0]
stateproof=json.loads((r/'page-state-proof.json').read_text())
activitypath='app/src/main/java/com/rabie/tv2/features/main/MainActivity.kt'
statepath='domain/src/main/kotlin/com/rabie/tv2/domain/catalogue/CataloguePageCoordinator.kt'
assert base[activitypath].decode().count(stateproof['activity_before'])==1
assert stateproof['activity_after']==direct['activity_before']
assert groupsession(base[activitypath].decode().replace(stateproof['activity_before'],direct['activity_after'],1))==current[activitypath].decode()
assert stateproof['domain_before']==base[statepath].decode()
assert stateproof['domain_before']+stateproof['domain_state']==transitions['domain_before']
assert transitions['domain_after']==coordinatorstate['domain_before']
assert coordinatorstate['domain_after']==current[statepath].decode()
stateTest=current['app/src/test/java/com/rabie/tv2/CataloguePageCoordinatorTest.kt'].decode()
assert 'internal class FrozenPageFields191 {\n'+stateproof['activity_before'] in stateTest
assert 'internal class GroupedPageFields191 {\n'+stateproof['activity_after'] in stateTest
assert 'internal class PageScreen191 {\n'+stateproof['activity_after'] in stateTest
for suffix,holder in [('M','stalkerMoviePageState'),('S','stalkerSeriesPageState')]:
 for stem,field,typ in [('stPageNext','nextPage','Int'),('stInFlight','inFlight','Int'),('stDone','done','Boolean'),('stFin','finished','Boolean')]:
  assert 'internal var '+stem+suffix+': '+typ+'\n    get() = '+holder+'.'+field+'\n    set(value) { '+holder+'.'+field+' = value }' in stateproof['activity_after']
# This increment is only direct holder access; preserve all request/session statements otherwise.
for file,v in direct['files'].items():
 assert directstate(v['before'])==v['after']==transitions['files'][file]['before']
 assert transitionstate(v['after'])==transitions['files'][file]['after']
 assert directcoordinator(transitions['files'][file]['after'])==current[file].decode()
 assert not any(re.search(r'\b'+old+r'\b',v['after']) for old in direct['mapping'])
sessionpath='app/src/main/java/com/rabie/tv2/features/sources/MainStalkerSession.kt'
assert direct['files'][sessionpath]['before']==base[sessionpath].decode()
assert direct['activity_after']==stateproof['activity_after'][:stateproof['activity_after'].index('internal var stPageNextM:')]
assert 'internal class DirectPageState191 {\n'+direct['activity_after'] in stateTest
for old in direct['mapping']:
 for filename,content in current.items():
  if filename.startswith('app/src/main/') and filename.endswith(('.kt','.java')):
   assert not re.search(r'\b'+old+r'\b',content.decode()),(old,filename)
for name,copy in direct['response_test_copies'].items():
 assert copy==directstate(responseproof[name]['test_adapter'])
 assert storestate(transitionstate(copy)) in pageTest
assert direct['coordinator_test_helper']==coordinatorstate['helper_before'].replace('MainActivity.','PageScreen191.')
assert coordinatorstate['helper_after']==helper
# State transition extraction adds only methods to the existing holder.
assert transitions['domain_before'][:-2]+transitions['methods']+'}\n'==transitions['domain_after']
assert 'nextPage = 1\n        inFlight = 0\n        done = false\n        finished = false' in transitions['methods']
assert 'if (stop) done = true\n        inFlight--' in transitions['methods']
for holder in ['stalkerMoviePageState','stalkerSeriesPageState']:
 assert [holder+'.nextPage = 1; '+holder+'.inFlight = 0; '+holder+'.done = false; '+holder+'.finished = false',holder+'.reset191()'] in transitions['rules']
 assert ['if (stop) '+holder+'.done = true; '+holder+'.inFlight--;',holder+'.complete191(stop);'] in transitions['rules']
# Replace only the four property-forwarding port with direct stable state plus dispatch/UI callbacks.
expected=coordinatorstate['domain_before'].replace('    fun load(page: Int)\n    fun onFinished()\n','').replace('    private val maxPages: Int\n','    private val maxPages: Int,\n    private val load: (Int) -> Unit,\n    private val onFinished: () -> Unit\n').replace('port.load(page)','load(page)').replace('port.onFinished()','onFinished()').replace('class CataloguePageState {','class CataloguePageState : CataloguePagePort {')
for prop,typ,value in [('nextPage','Int','0'),('inFlight','Int','0'),('done','Boolean','false'),('finished','Boolean','false')]:
 expected=expected.replace('    var '+prop+': '+typ+' = '+value,'    override var '+prop+': '+typ+' = '+value)
assert expected==coordinatorstate['domain_after']
assert 'val state = if (movies) stalkerMoviePageState else stalkerSeriesPageState' in helper
assert 'state, ST_WINDOW, ST_MAX_PAGES' in helper
assert 'if (movies) loadStalkerMoviesPage(categoryId, categoryName, page)' in helper
assert 'else loadStalkerSeriesPage(categoryId, categoryName, page)' in helper
assert 'runOnUiThread { showLoading(false); renderGallery("root") }' in helper
assert 'object :' not in helper
processorproof=json.loads((r/'series-processor191-proof.json').read_text())
processortest=json.loads((r/'series-processor191-test-copy.json').read_text())
processorpath='data/src/main/java/com/rabie/tv2/data/sources/StalkerSeriesProcessor.kt'
assert processorproof['before'] in base[path].decode()
assert processorproof['add_before'] in base[path].decode()
assert processorproof['after'] in current[path].decode()
assert processorproof['add_after'] in current[path].decode()
body=processorproof['before'][processorproof['before'].index('{')+1:processorproof['before'].rfind('}')]
for old,new in processorproof['body_changes']:
 assert old in body
 body=body.replace(old,new)
assert processorproof['data_process']=='fun process(items: JSONArray, onDone: () -> Unit): Int {'+body+'}'
assert processorproof['data_prior_process'] in base[processorpath].decode()
assert base[processorpath].decode().replace(processorproof['data_prior_process'],'    '+processorproof['data_process']+'\n\n',1)==current[processorpath].decode()
seriesTest=current['app/src/test/java/com/rabie/tv2/StalkerSeriesProcessorTest.kt'].decode()
assert processortest['adapter']==processorproof['after'].replace('MainActivity.','SeriesScreen191.').replace('StalkerSeriesProcessor<Ch>','StalkerSeriesProcessor<MainActivity.Ch>')
assert processortest['add_adapter']==processorproof['add_after'].replace('MainActivity.','SeriesScreen191.')
assert processortest['frozen']==processorproof['before'].replace('MainActivity.','SeriesScreen191.').replace('processStalkerSeriesItems','frozenProcess191').replace('MutableList<Ch>','MutableList<MainActivity.Ch>').replace('var seasonFolder: Ch','var seasonFolder: MainActivity.Ch').replace('addStalkerEpisodesFromArray','frozenAddNested191')
assert processortest['frozen_add']==processorproof['add_before'].replace('MainActivity.','SeriesScreen191.').replace('addStalkerEpisodesFromArray','frozenAddNested191')
for key in ['adapter','add_adapter','frozen','frozen_add','corrected_test']:
 assert processortest[key] in seriesTest
assert 'var nested: JSONArray = item.optJSONArray(' in processorproof['data_process']
evidencepath='app/src/test/java/com/rabie/tv2/Evidence185RegressionTest.kt'
assert base[evidencepath].decode().replace(processortest['evidence185_test_before'],processortest['evidence185_test_after'],1)==current[evidencepath].decode()
# Live transport/request skeleton is exactly191 apart from the earlier verified reader relocation.
livebaseline=re.search(r'^internal fun MainActivity.fetchStalkerLive.*$',base[catpath].decode(),re.M).group()
assert livebaseline.replace('MacCatalogueJson148.elements(response)','com.rabie.tv2.data.sources.CatalogueReplySource.elements148(response)')==liveproof['before']
assert liveproof['before'].replace(liveproof['loop'],liveproof['replacement'],1)==liveproof['after']
assert liveproof['after'] in cat
body=liveproof['loop']
for old,new in liveproof['loop_changes']:
 assert old in body
 body=body.replace(old,new)
assert liveproof['method'].endswith('{ '+body+' }')
livepath='data/src/main/java/com/rabie/tv2/data/sources/StalkerLiveRepository.kt'
assert liveproof['data_before']==base[livepath].decode()
assert liveproof['data_after']==current[livepath].decode()
assert liveproof['data_before'][:-2]+'    companion object {\n        /** Actual191 loop; caller keeps its whole-response catch/finally and storage locks. */\n        '+liveproof['method']+'\n    }\n}\n'==liveproof['data_after']
assert 'DefaultRetryPolicy(12000, 2, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT)' in liveproof['after']
livecopy=json.loads((r/'live-decode191-test-copy.json').read_text())
def liveadapt(body):return body.replace('var ch: Ch = Ch();','var ch: MainActivity.Ch = MainActivity.Ch();').replace('createEntry = { Ch() }','createEntry = { MainActivity.Ch() }').replace('ArrayList<Ch>','ArrayList<MainActivity.Ch>')
assert livecopy['actual']=='private fun LiveDecodeScreen191.actualReply191(response:String,basePath:String,onComplete:Runnable) { '+liveadapt(liveproof['listener_after'])+' }'
assert livecopy['frozen']=='private fun LiveDecodeScreen191.frozenReply191(response:String,basePath:String,onComplete:Runnable) { '+liveadapt(liveproof['listener_before'])+' }'
for key,methodbody in [('before',liveproof['listener_before']),('after',liveproof['listener_after'])]:
 production=liveproof[key]
 start=production.index('response -> ')+len('response -> ')
 assert production[start:production.index('}, Response.ErrorListener',start)]==methodbody
for copy in livecopy.values():assert copy in current['app/src/test/java/com/rabie/tv2/StalkerLiveRepositoryTest.kt'].decode()
# Move only191 grouped-insertion policy, preserving each monitor read and both lock blocks.
assert storageproof['data_after']==current[pagepath].decode()
assert storageproof['method'] in current[pagepath].decode()
a=storageproof['data_before'].index('    companion object {')+len('    companion object {')
assert storageproof['data_before'][:a]+'\n        /**191 grouped insertion policy; suppliers retain current collection/monitor identity reads. */\n        '+storageproof['method']+'\n'+storageproof['data_before'][a:]==storageproof['data_after']
for name,v in storageproof['entries'].items():
 body=v['before']
 for old,new in [(v['variable'],'entry'),(v['duplicate'],'duplicate'),(v['existing'],'existing'),(v['previous'],'previous')]:
  body=re.sub(r'\b'+old+r'\b',new,body)
 body=body.replace('database','database()')
 body=re.sub(r'\b'+v['group']+r'\b','groups()',body)
 body=body.replace('isKidsMode && isAdultContent(entry)','!allow(entry)').replace('return@accept false','return false').replace('return@accept true','return true').replace('MutableList<Ch>','MutableList<T>').replace('ArrayList<Ch>','ArrayList<T>')
 assert body.endswith('; false')
 assert body[:-len('; false')]+'; return false;'==storageproof['method_body']
 assert v['after'] in cat and v['after'] in pageTest
assert storageproof['method'].endswith('{ '+storageproof['method_body']+' }')
assert contentproof['before'] in base[sessionpath].decode()
assert contentproof['after'] in current[sessionpath].decode()
contentdomain='domain/src/main/kotlin/com/rabie/tv2/domain/sources/StalkerContentCoordinator.kt'
assert contentproof['domain_unchanged']==base[contentdomain].decode()==topupproof['domain_before']
assert topupproof['domain_after']==publishproof['domain_before']
assert publishproof['domain_after']==topupowner['content_before']
assert topupowner['content_after']==current[contentdomain].decode()
assert 'StalkerContentCoordinator(port).load(basePath)' in contentproof['after']
assert 'valid' not in contentproof['after'].split('StalkerContentCoordinator(port)')[1]
for statement in ['loadingCounter.set(count)','loadingCounter.decrementAndGet()',
 'get() = failoverSilent','get() = loadedThisSession','set(value) { loadedThisSession = value }',
 'live.size + stalkerMovieCategories.size + stalkerSeriesCategories.size',
 'synchronized(live) { for (items in catalogueSnapshot136(live).values) count += items.size }',
 'fetchStalkerGenres(base, Runnable { done() })','fetchStalkerLive(base, Runnable { done() })',
 'loadStalkerMovieCategories(base, Runnable { done() })','loadStalkerSeriesCategories(base, Runnable { done() })',
 'handler.postDelayed({ action() }, delay)','handler.post { action() }','runOnUiThread { action() }']:
 assert statement in contentproof['after']
contentcopy=json.loads((r/'content-orchestration191-test-copy.json').read_text())
contentTest=current['app/src/test/java/com/rabie/tv2/StalkerCategoryRepositoryTest.kt'].decode()
for key,name in [('actual','actualContent191'),('frozen','frozenContent191')]:
 expected=contentproof['after' if key=='actual' else 'before'].replace('MainActivity.','ContentScreen191.').replace('fetchStalkerContent(',name+'(',1)
 expected,count=re.subn(r'Toast\.makeText\((?:this@fetchStalkerContent|this),\s*"⚠️ لم يتم جلب محتوى — تحقق من الحساب"\s*, Toast.LENGTH_LONG\)\.show\(\)', 'emptyNotice191()',expected)
 assert count==1
 assert expected==contentcopy[key]
 assert pendingDirectCopies191(topupOwner191(expected)) in contentTest
assert topupproof['before'] in base[sessionpath].decode()
assert topupproof['before'].count(topupproof['publish_body'])==2
assert topupproof['after'].count(topupproof['publish_body'])==1
assert publish191(topupproof['after']) in current[sessionpath].decode()
assert topupproof['domain_before'][:-2]+'    companion object {\n        /**191 reconnect index top-up: separate late-read request and presentation callbacks. */\n        '+topupproof['method']+'\n    }\n}\n'==topupproof['domain_after']
for statement in ['clear = { clearLinkCache() }','movies = { done -> loadStalkerMovieCategories(stalkerBasePath, Runnable { done() }) }','series = { done -> loadStalkerSeriesCategories(stalkerBasePath, Runnable { done() }) }']:
 assert statement in topupproof['after']
topupcopy=json.loads((r/'reconnect-topup191-test-copy.json').read_text())
for key,name in [('actual','actualTopUp191'),('frozen','frozenTopUp191')]:
 expected=topupproof['after' if key=='actual' else 'before'].replace('MainActivity.','ContentScreen191.').replace('finishStalkerReconnect(',name+'(',1)
 assert expected==topupcopy[key]
 assert pendingDirectCopies191(topupOwner191(expected)) in contentTest
sessiondomain='domain/src/main/kotlin/com/rabie/tv2/domain/sources/StalkerSessionCoordinator.kt'
assert sessionstorage['domain_before']==base[sessiondomain].decode()
assert sessionstorage['domain_before']+sessionstorage['state']==sessiontransitions['domain_before']
assert sessiontransitions['domain_after']==handshakepolicy['domain_before']
assert handshakepolicy['domain_after']==profilepolicy['domain_before']
assert profilepolicy['domain_after']==settingspolicy['domain_before']
assert settingspolicy['domain_after']==headerproof['domain_before']
assert headerproof['domain_after']==pathproof['domain_before']
assert pathproof['domain_after']==macproof['domain_before']
assert macproof['domain_after']==endpointproof['domain_before']
assert endpointproof['domain_after']==gateproof['domain_before']
assert gateproof['domain_after']==reconnectstate['domain_before']
assert reconnectstate['domain_after']==bootstrapflow['domain_before']
assert bootstrapflow['domain_after']==endpointrules['session_before']
assert endpointrules['session_after']==sourcestate['domain_before']
assert sourcestate['domain_after']==acceptedapi['domain_before']
assert acceptedapi['domain_after']==reconnectowner['domain_before']
assert reconnectowner['domain_after']==settingsowner['domain_before']
assert settingsowner['domain_after']==handshakeowner['domain_before']
assert handshakeowner['domain_after']==flowowner['domain_before']
assert flowowner['domain_after']==retirement['domain_before']
assert retirement['domain_after']==initialstate['domain_before']
assert initialstate['domain_after']==pendingstate['domain_before']
assert pendingstate['domain_after']==limitproof['domain_before']
assert limitproof['domain_after']==scheduling['domain_before']
assert scheduling['domain_after']==profileretry['domain_before']
assert profileretry['domain_after']==pipeline['domain_before']
assert pipeline['domain_after']==reconnectprepare['domain_before']
assert reconnectprepare['domain_after']==bootstrapprepare['domain_before']
assert bootstrapprepare['domain_after']==headerowner['domain_before']
assert headerowner['domain_after']==sessionrollback['domain_before']
assert sessionrollback['domain_after']==current[sessiondomain].decode()
for old,new in sessionstorage['blocks']:
 assert old in base[activitypath].decode()
 assert new in current[activitypath].decode()
for old,field,typ in sessionstorage['fields']:
 expected='internal var '+old+': '+typ+'\n    get() = stalkerSessionState.'+field+'\n    set(value) { stalkerSessionState.'+field+' = value }'
 assert any(expected in new for _,new in sessionstorage['blocks'])
sessionTest=current['app/src/test/java/com/rabie/tv2/StalkerSessionCoordinatorTest.kt'].decode()
assert 'internal class FrozenSessionFields191 {\n'+''.join(x[0] for x in sessionstorage['blocks']) in sessionTest
assert 'internal class GroupedSessionFields191 {\n'+''.join(x[1] for x in sessionstorage['blocks']) in sessionTest
assert current[activitypath].decode().count(sessionstorage['declaration'])==1
assert 'class StalkerSessionState191 {' in sessionstorage['state']
assert 'var headers: MutableMap<String, String> = HashMap<String, String>()' in sessionstorage['state']
assert credentials191(sessiontransitions['session_before'])==sessiontransitions['session_after']
assert policy191(wire191(parsed191(sessiontransitions['session_after'])))==current[sessionpath].decode()
assert sessiontransitions['domain_before'][:-2]+sessiontransitions['methods']+'}\n'==sessiontransitions['domain_after']
assert 'token = value\n        headers.put("Authorization", "Bearer " + value)' in sessiontransitions['methods']
assert 'token = ""\n        cookie = ""\n        headers.clear()' in sessiontransitions['methods']
assert sessiontransitions['handshake_before'] in base[sessionpath].decode()
assert credentials191(sessiontransitions['handshake_before'])==sessiontransitions['handshake_after']
assert sessiontransitions['handshake_after']==tokendecoder['before']
assert tokendecoder['after']==sessionwire['functions']['performHandshake']['before']
assert sessionwire['functions']['performHandshake']['after']==handshakepolicy['before']
assert handshakeOwner191(handshakepolicy['after']) in current[sessionpath].decode()
assert credentials191(sessiontransitions['listener_before'])==sessiontransitions['listener_after']
for key in ['before','after']:
 production=sessiontransitions['handshake_'+key]
 a=production.index('response -> ')+len('response -> ')
 assert production[a:production.index('}, Response.ErrorListener',a)]==sessiontransitions['listener_'+key]
handshakecopy=json.loads((r/'session-transitions191-test-copy.json').read_text())
for key,name in [('actual','actualHandshakeReply191'),('frozen','frozenHandshakeReply191')]:
 expected='private fun GroupedSessionFields191.'+name+'(response:String,base:String,mac:String,attempt:Int) { '+sessiontransitions['listener_'+('after' if key=='actual' else 'before')]+' }'
 assert expected==handshakecopy[key]
 assert policytests191(expected if key=='frozen' else expected.replace(tokendecoder['listener_before'],tokendecoder['listener_after'],1)) in sessionTest
assert tokendecoder['before'].replace(tokendecoder['segment'],tokendecoder['replacement'],1)==tokendecoder['after']
assert tokendecoder['segment'].startswith(tokendecoder['prefix'])
assert tokendecoder['segment'].endswith(tokendecoder['removed_missing_js_branch'])
assert tokendecoder['replacement']=='var token: String? = com.rabie.tv2.data.sources.StalkerTokenDecoder.read(response); '+tokendecoder['segment'][len(tokendecoder['prefix']):-len(tokendecoder['removed_missing_js_branch'])]
tokenpath='data/src/main/java/com/rabie/tv2/data/sources/StalkerTokenDecoder.kt'
assert current[tokenpath]==base[tokenpath]
assert tokendecoder['frozen_token']=='private fun frozenHandshakeToken191(response: String): String? { '+tokendecoder['prefix']+'return token; }; return null; }'
assert tokendecoder['frozen_token'] in sessionTest
tokencopy=json.loads((r/'handshake-decoder191-test-copy.json').read_text())
assert tokencopy['actual']=='private fun GroupedSessionFields191.actualHandshakeReply191(response:String,base:String,mac:String,attempt:Int) { '+tokendecoder['listener_after']+' }'
assert policytests191(tokencopy['actual']) in sessionTest
for key in ['before','after']:
 production=tokendecoder[key]
 a=production.index('response -> ')+len('response -> ')
 assert production[a:production.index('}, Response.ErrorListener',a)]==tokendecoder['listener_'+key]
# Session HTTP construction delegates to the existing unchanged Volley data sender.
for name,v in sessionwire['functions'].items():
 old=v['before'];variable=v['request_variable'];url=v['url_variable']
 start='var '+variable+': StringRequest = object : StringRequest(Request.Method.GET, '+url+', Response.Listener<String> { response -> '
 a=old.index(start);b=old.index('}, Response.ErrorListener { error -> ',a);c=old.index('}) {override fun getHeaders()',b)
 assert old[a+len(start):b]==v['success']
 assert old[b+len('}, Response.ErrorListener { error -> '):c]==v['error']
 expected=old[:a]+'legacyStalkerText191('+('5000' if v['timeout']==5000 else '')+').get('+url+', success@{ response -> '+v['success'].replace('return@Listener','return@success')+'}, error@{ error -> '+v['error'].replace('return@ErrorListener','return@error')+'}) }'
 assert expected==v['after']
 assert policy191(v['after']) in current[sessionpath].decode()
 assert 'DefaultRetryPolicy('+str(v['timeout'])+', 1, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT)' in old[c:]
 assert 'HashMap(stalkerHeaders); h.put(      "Cookie"      , stalkerCookie); return h;' in old[c:]
 assert not re.search(r'\berror\b',v['error'])
 if name!='performHandshake':assert old in base[sessionpath].decode()
assert sessionwire['factory_before'].replace('legacyStalkerText191()', 'legacyStalkerText191(timeoutMillis: Int = 300000)',1).replace('requestQueue, REQUEST_TAG, 300000,','requestQueue, REQUEST_TAG, timeoutMillis,',1)==sessionwire['factory_after']
assert sessionwire['factory_after'] in sessiontransport
wirecopies=json.loads((r/'session-transport191-test-copy.json').read_text())
def wirescreen(text):return re.sub(r'Toast\.makeText\(this,\s*"❌ فشل الاتصال"\s*, Toast.LENGTH_LONG\)\.show\(\)','notice191()',text.replace('MainActivity.','SessionWireScreen191.'))
for name,v in sessionwire['functions'].items():
 assert wirescreen(v['after'])==wirecopies[name]['actual']
 assert policytests191(wirecopies[name]['actual']) in sessionTest
 old=v['before'];variable=v['request_variable'];url=v['url_variable']
 start='var '+variable+': StringRequest = object : StringRequest(Request.Method.GET, '+url+', Response.Listener<String> { response -> '
 a=old.index(start);end=old.index('}) {override fun getHeaders()',a)
 h=old.index('var h: MutableMap',end);hend=old.index(' } };',h)
 header=old[h:hend].replace('return h;','return@headers h;')
 assert header==wirecopies[name]['frozen_header']
 frozen=old[:a]+'RecordedSessionText191(requestQueue, REQUEST_TAG, '+str(v['timeout'])+', headers@{ '+header+' }).get('+url+', Listener@{ response -> '+v['success']+'}, ErrorListener@{ error -> '+v['error']+'}) }'
 frozen=wirescreen(frozen)
 for orig,new in [('performHandshake','frozenPerformHandshake191'),('fetchStalkerProfile','frozenFetchProfile191'),('fetchStalkerSettings','frozenFetchSettings191')]:frozen=re.sub(r'\b'+orig+r'\b',new,frozen)
 assert frozen==wirecopies[name]['frozen']
 assert frozen in sessionTest
assert wirecopies['factory']==sessionwire['factory_after'].replace('MainActivity.','SessionWireScreen191.').replace('com.rabie.tv2.data.sources.VolleyStalkerTransport(','RecordedSessionText191(')
assert wirecopies['factory'].replace(headerowner['old'],headerowner['new'],1) in sessionTest
# Activate only the isolated actual191 bootstrap policy; retain the live-group renewal API byte-for-byte.
prior=handshakepolicy['domain_before'];a=prior.index('\n}\n\n/** Actual191 session storage')
assert prior[:a]+'\n    companion object {\n        /** Actual191 bootstrap policy only; leave the separate live-group renewal API above unchanged. */\n        '+handshakepolicy['method']+'\n    }'+prior[a:]==handshakepolicy['domain_after']
old=handshakepolicy['before']
assert old[old.index('runOnUiThread'):old.index('; return; };')]==handshakepolicy['failed']
a=old.index('var paths:');b=old.index('legacyStalkerText191(5000).get(',a)
assert old[a:b]==handshakepolicy['paths']
assert handshakepolicy['paths'] in handshakepolicy['method']
for statement in ['if (attempt >= maxRetries) { failed(); return }','val token = readToken(response)',
 'if (token != null && !token.isEmpty()) { acceptToken(token); profile() }','else retry()',
 '} catch (_: Exception) { retry() }','}, { retry() })']:
 assert statement in handshakepolicy['method']
for statement in ['base, attempt, MAX_RETRIES',
 'request = { url, success, error -> legacyStalkerText191(5000).get(url, success) { error() } }',
 'readToken = { response -> com.rabie.tv2.data.sources.StalkerTokenDecoder.read(response) }',
 'acceptToken = { token -> stalkerSessionState.acceptToken191(token) }',
 'profile = { fetchStalkerProfile(base, mac, 0) }',
 'retry = { handler.postDelayed({ -> performHandshake(base, mac, attempt + 1) }, 500) }',
 'failed = { '+handshakepolicy['failed']+' }']:
 assert statement in handshakepolicy['after']
assert policycopies['prior_wire']==wirecopies['performHandshake']['actual']
assert policycopies['prior_listener']==tokencopy['actual']
assert wirescreen(handshakepolicy['after'])==policycopies['wire_actual']
assert handshakeOwnerTests191(policycopies['wire_actual']) in sessionTest
expected=handshakepolicy['after'].replace('MainActivity.performHandshake(base: String, mac: String, attempt: Int)','GroupedSessionFields191.actualHandshakeReply191(response: String, base: String, mac: String, attempt: Int)',1)
expected=re.sub(r'Toast\.makeText\(this,\s*"❌ فشل الاتصال"\s*, Toast.LENGTH_LONG\)\.show\(\)','notice191()',expected).replace('legacyStalkerText191(5000).get(url, success) { error() }','success(response)')
assert expected==policycopies['listener_actual']
assert handshakeOwnerTests191(expected) in sessionTest
livegroup='app/src/main/java/com/rabie/tv2/features/sources/MainStalkerLiveGroups.kt'
assert current[livegroup]==base[livegroup]
assert profilepolicy['domain_before'].replace('fun handshake191(',profilepolicy['method']+'fun handshake191(',1)==profilepolicy['domain_after']
assert profilepolicy['before']==sessionwire['functions']['fetchStalkerProfile']['after']
assert profilepolicy['actual_test']==profilepolicy['after'].replace('MainActivity.','SessionWireScreen191.')
assert flowOwnerTests191(profilepolicy['actual_test']) in sessionTest
assert profilepolicy['prefix'] in profilepolicy['before'] and profilepolicy['prefix'] in profilepolicy['method']
assert 'if (attempt < paths!!.size - 1) retry(attempt + 1) else settings()' in profilepolicy['method']
assert settingspolicy['domain_before'].replace('fun profile191(',settingspolicy['method']+'fun profile191(',1)==settingspolicy['domain_after']
assert settingspolicy['before']==sessionwire['functions']['fetchStalkerSettings']['after']
assert settingspolicy['prior_test']==wirecopies['fetchStalkerSettings']['actual']
assert settingspolicy['actual_test']==settingspolicy['after'].replace('MainActivity.','SessionWireScreen191.')
assert settingsOwnerTests191(settingspolicy['actual_test']) in sessionTest
assert 'if (reconnectOnly()) { clearReconnect(); finishReconnect() }' in settingspolicy['method']
assert 'else content()' in settingspolicy['method']
assert 'request(settingsUrl, { complete() }, { complete() })' in settingspolicy['method']
for binding in ['legacyStalkerText191().get(url, success) { error() }','reconnectOnly = { stalkerReconnectOnly }','clearReconnect = { stalkerReconnectOnly = false }','finishReconnect = { finishStalkerReconnect() }','content = { fetchStalkerContent(base, mac) }']:
 assert binding in settingspolicy['after']
assert headers191(headerproof['before'])==path191(headerproof['after'])==current[sessionpath].decode()
pos=headerproof['domain_before'].index('    /** Original191 successful handshake')
assert headerproof['domain_before'][:pos]+headerproof['method']+'\n'+headerproof['domain_before'][pos:]==headerproof['domain_after']
assert headerproof['block'].replace('stalkerHeaders','headers') in headerproof['method']
assert headerproof['block'].replace('stalkerHeaders','frozen.headers') in sessionTest
assert 'headers.clear' not in headerproof['method']
assert headerproof['rules'][1][0]==headerproof['rules'][0][0].replace('base +','finalBase +')
assert headerproof['rules'][0][1]=='stalkerSessionState.configureHeaders191(host, base)'
assert headerproof['rules'][1][1]=='stalkerSessionState.configureHeaders191(host, finalBase)'
assert pathproof['before']==headerproof['after']
assert pathproof['before'].count(pathproof['old'])==2
assert path191(pathproof['before'])==mac191(pathproof['after'])==current[sessionpath].decode()
assert pathproof['domain_before'].replace('fun settings191(',pathproof['method']+'fun settings191(',1)==pathproof['domain_after']
assert pathproof['old']==pathproof['block']+'base += cleanPath;'
assert pathproof['new']=='base += com.rabie.tv2.domain.sources.StalkerSessionCoordinator.cleanPortalPath191(path);'
assert pathproof['block'] in pathproof['method'] and pathproof['block'] in sessionTest
assert macproof['before']==pathproof['after']
assert mac191(macproof['before'])==endpoint191(macproof['after'])==current[sessionpath].decode()
assert macproof['domain_before'].replace('fun cleanPortalPath191(',macproof['method']+'fun cleanPortalPath191(',1)==macproof['domain_after']
assert macproof['clean'] in macproof['method'] and macproof['clean'] in sessionTest
assert macproof['format'] in macproof['method'] and macproof['format'] in sessionTest
for index,action in enumerate(['return','throw Exception(      "⚠️ عنوان MAC غير صالح"      )']):
 old,new=macproof['rules'][index]
 assert old==macproof['clean']+'if (macClean.length != 12) '+action+'; mac = '+macproof['format']+';'
 assert new=='mac = com.rabie.tv2.domain.sources.StalkerSessionCoordinator.formatMac191(mac) ?: '+action+';'
assert endpointproof['before']==macproof['after']
assert endpoint191(endpointproof['before'])==gate191(endpointproof['after'])==current[sessionpath].decode()
pos=endpointproof['domain_before'].index('    /** Original191 ordered header writes')
assert endpointproof['domain_before'][:pos]+endpointproof['method']+endpointproof['domain_before'][pos:]==endpointproof['domain_after']
for index,address in enumerate(['mac','finalMac']):
 old,new=endpointproof['rules'][index]
 assert old=='stalkerBasePath = base; stalkerMac = mac; stalkerCookie =       "mac="       + '+address+' +       "; stb_lang=ar; timezone=Europe/London"      ;'
 assert new=='stalkerSessionState.configureEndpoint191(base, mac);'
assert 'var finalBase: String = base; var finalMac: String = mac;' in endpointproof['before']
assert endpointproof['method'].index('basePath = base')<endpointproof['method'].index('mac = address')<endpointproof['method'].index('cookie = "mac=" + address + "; stb_lang=ar; timezone=Europe/London"')
assert gateproof['before'] in endpointproof['after']
assert reconnectstate191(gateproof['after']) in current[sessionpath].decode()
assert gateproof['domain_before'].replace('fun formatMac191(',gateproof['method']+'fun formatMac191(',1)==gateproof['domain_after']
assert 'connect = connect@{ '+re.sub(r'\breturn\b','return@connect',gateproof['body'])+' }' in gateproof['after']
assert gateproof['before']=='internal fun MainActivity.reconnectStalkerIfNeeded(force: Boolean = false) { try { '+gateproof['gate']+gateproof['body']+' } catch (e: Exception) { stalkerReconnectOnly = false; } }'
for text in ['if (!isServer()) return','if (reconnecting()) return','if (!force && base().isNotEmpty() && token().isNotEmpty()) return','if (force) { clearToken(); clearCache() }','connect()','} catch (_: Exception) { failed() }']:assert text in gateproof['method']
for text in ['isServer = { isStalkerServer() }','reconnecting = { stalkerReconnectOnly }','base = { stalkerBasePath }','token = { stalkerToken }','clearToken = { stalkerToken = "" }','clearCache = { clearLinkCache() }','failed = { stalkerReconnectOnly = false }']:assert text in gateproof['after']
assert reconnectstate191(reconnectstate['before'])==address191(reconnectstate['after'])==current[sessionpath].decode()
assert reconnectstate['before'].count(reconnectstate['old'])==1
pos=reconnectstate['domain_before'].index('    /** Original191 endpoint writes')
assert reconnectstate['domain_before'][:pos]+reconnectstate['method']+reconnectstate['domain_before'][pos:]==reconnectstate['domain_after']
assert reconnectstate['old']=='stalkerSessionState.configureEndpoint191(base, mac); stalkerHeaders.clear(); stalkerSessionState.configureHeaders191(host, base); stalkerReconnectOnly = true;'
assert reconnectstate['new']=='stalkerSessionState.prepareReconnect191(base, mac, host);'
steps=['configureEndpoint191(base, address)','headers.clear()','configureHeaders191(host, base)','reconnectOnly = true']
assert [reconnectstate['method'].index(x) for x in steps]==sorted(reconnectstate['method'].index(x) for x in steps)
assert 'prepareReconnect191(base, mac, host); performHandshake(base, mac, 0);' in reconnectstate['after']
assert addressproof['before']==reconnectstate['after']
assert address191(addressproof['before'])==reconnectaddress191(addressproof['after'])==current[sessionpath].decode()
endpointfile='domain/src/main/kotlin/com/rabie/tv2/domain/sources/StalkerPortalEndpoint.kt'
assert base[endpointfile].decode()==reconnectaddress['domain_before']
assert endpointrules['endpoint_before']==reconnectaddress['domain_after']
assert current[endpointfile].decode()==endpointrules['endpoint_after']
expected=addressproof['old'].replace('var uri: Uri = Uri.parse(portalUrl);','val uri = parse(portalUrl);').replace('uri.getHost()','uri.host').replace('uri.getPort()','uri.port').replace('uri.getScheme()','uri.scheme').replace('uri.getPath()','uri.path').replace('uri.getQueryParameter(','uri.queryParameter(')
assert expected==addressproof['frozen'] and endpointRuleCopies191(expected) in sessionTest
expected=addressproof['new'].replace('Uri.parse(input)','parse(input)').replace('uri.getQueryParameter(name)','uri.queryParameter(name)')
assert expected==addressproof['actual'] and uriTests191(expected) in sessionTest
assert 'host = endpoint.host; base = endpoint.base; mac = endpoint.mac;' in addressproof['new']
assert reconnectaddress['before']==addressproof['after']
assert reconnectaddress191(reconnectaddress['before'])==bootstrapflow191(reconnectaddress['after'])==current[sessionpath].decode()
pos=reconnectaddress['domain_before'].rfind('}')
assert reconnectaddress['domain_before'][:pos]+reconnectaddress['method']+reconnectaddress['domain_before'][pos:]==reconnectaddress['domain_after']
expected=reconnectaddress['old'].replace('var uri: Uri = Uri.parse(u);','val uri = parse(url);').replace('Uri.parse(server.url).getQueryParameter("mac")','parse(queryUrl()).queryParameter("mac")').replace('uri.getHost()','uri.host').replace('uri.getPort()','uri.port').replace('uri.getScheme()','uri.scheme').replace('uri.getPath()','uri.path').replace('return@connect','return null')
assert expected==reconnectaddress['body'] and endpointRuleCopies191(expected) in sessionTest and expected in reconnectaddress['method']
assert reconnectaddress['test_adapter']==reconnectaddress['adapter'].replace('Uri.parse(input)','parse(input)').replace('uri.getQueryParameter(name)','uri.queryParameter(name)')
assert uriTests191(reconnectaddress['test_adapter']) in sessionTest
assert reconnectaddress['new']=='val endpoint = com.rabie.tv2.domain.sources.StalkerPortalEndpoint.prepareReconnect(u, mac, { server.url }, '+reconnectaddress['adapter']+') ?: return@connect; val base = endpoint.base; val host = endpoint.host; mac = endpoint.mac;'
assert bootstrapflow['before']==reconnectaddress['after']
assert bootstrapflow191(bootstrapflow['before'])==publish191(bootstrapflow['after'])==current[sessionpath].decode()
assert bootstrapflow['domain_before'].replace('fun reconnect191(',bootstrapflow['method']+'fun reconnect191(',1)==bootstrapflow['domain_after']
assert bootstrapflow['offline'] in bootstrapflow['old'] and bootstrapflow['offline'] in bootstrapflow['new']
assert bootstrapflow['prepare'] in bootstrapflow['old'] and bootstrapflow['prepare'] in bootstrapflow['new']
assert bootstrapflow['invalid'] in bootstrapflow['old'] and bootstrapflow['invalid'] in bootstrapflow['new']
assert bootstrapflow['tail'] in bootstrapflow['old'] and bootstrapflow['tail'] in bootstrapflow['new']
assert 'if (!online()) { offline(); return }' in bootstrapflow['method']
assert 'val endpoint = try { prepare() } catch (e: Exception) { invalid(e); return }' in bootstrapflow['method']
assert 'connect(endpoint)' in bootstrapflow['method']
assert publishproof['before']==bootstrapflow['after']
assert publish191(publishproof['before'])==uri191(publishproof['after'])==current[sessionpath].decode()
assert publishproof['domain_before'].replace('fun topUp191(',publishproof['method']+'fun topUp191(',1)==publishproof['domain_after']
assert 'publish = { runOnUiThread { '+publishproof['new']+' } }' in publishproof['after']
for text in ['mode = { currentMode }','listReady = { isInit_rvG }','adapterReady = { isInit_groupAdapter }','empty = { groupAdapter.groups.isEmpty() }','markRebuild = { rebuildPending = true }','setMode = { setMode(currentMode) }','save = { saveSmartCache() }']:assert text in publishproof['new']
assert 'if ((mode().equals("movie") || mode().equals("series")) && listReady() && adapterReady() && empty())' in publishproof['method']
assert 'markRebuild(); setMode()' in publishproof['method']
assert 'save()' in publishproof['method'] and '} catch (_: Exception) {}' in publishproof['method']
assert uriproof['before']==publishproof['after']
assert uri191(uriproof['before'])==topupOwner191(uriproof['after'])==current[sessionpath].decode()
assert uriproof['before'].count(uriproof['adapter'])==2
assert uriproof['adapter']==reconnectaddress['adapter']
assert uriproof['test_method']==uriproof['method'].replace('internal fun parseStalkerAddress191(input: String)','private fun adaptedPlatformAddress191(input: String, parse: (String) -> com.rabie.tv2.domain.sources.StalkerPortalEndpoint.Address)').replace('Uri.parse(input)','parse(input)').replace('uri.getQueryParameter(name)','uri.queryParameter(name)')
assert uriproof['test_method'] in sessionTest
assert uriproof['method']=="/** Platform URI seam shared by both preserved191 endpoint policies. */\ninternal fun parseStalkerAddress191(input: String): com.rabie.tv2.domain.sources.StalkerPortalEndpoint.Address {\n"+uriproof['adapter'][len('{ input ->\n'):-2].replace('    object :','    return object :',1)+'\n}\n\n'
assert endpointrules['session_before'].count(endpointrules['methods'])==1
expected=endpointrules['session_before'].replace(endpointrules['methods'],'',1)
for old,new in endpointrules['cleanup_rules']:expected=expected.replace(old,new,1)
assert expected==endpointrules['session_after']
assert endpointrules['methods'] in endpointrules['endpoint_after']
expected=endpointrules['endpoint_before'].replace(endpointrules['path'],'            base += cleanPortalPath191(path)',1).replace(endpointrules['mac'],'        mac = formatMac191(mac) ?: throw Exception("⚠️ عنوان MAC غير صالح")',1)
for name in ['cleanPortalPath191','formatMac191']:expected=expected.replace('com.rabie.tv2.domain.sources.StalkerSessionCoordinator.'+name,name)
pos=expected.rfind('}')
assert expected[:pos]+endpointrules['methods']+expected[pos:]==endpointrules['endpoint_after']
assert 'StalkerSessionCoordinator.cleanPortalPath191' not in sessionTest
assert 'StalkerSessionCoordinator.formatMac191' not in sessionTest
assert topupowner['session_before']==uriproof['after']
assert topupOwner191(topupowner['session_before'])==sourceState191(topupowner['session_after'])==current[sessionpath].decode()
assert topupowner['content_before'][:topupowner['content_before'].index('    companion object {')]+'}\n'==topupowner['content_after']
expected=topupowner['topup_before'].replace(topupowner['old_finish'],topupowner['new_finish'],1)
pos=expected.rfind('}')
assert expected[:pos]+'    companion object {\n'+topupowner['methods']+'    }\n'+expected[pos:]==topupowner['topup_after']
topupfile='domain/src/main/kotlin/com/rabie/tv2/domain/sources/StalkerReconnectTopUp.kt'
assert base[topupfile].decode()==topupowner['topup_before']
assert current[topupfile].decode()==topupowner['topup_after']
assert topupowner['new_finish']=='        topUp191(port::clearLinks, port::movies, port::series, ::completed)'
legacyendpoint=json.loads((r/'legacy-endpoint-rules191-proof.json').read_text())
legacyfile='domain/src/main/kotlin/com/rabie/tv2/domain/sources/StalkerReconnectEndpoint.kt'
assert base[legacyfile].decode()==legacyendpoint['before']
expected=legacyendpoint['before']
for old,new in legacyendpoint['rules']:
 assert expected.count(old)==1
 expected=expected.replace(old,new,1)
assert expected==legacyendpoint['after']==current[legacyfile].decode()
assert legacyendpoint['rules'][0]==[endpointrules['path'],'            base += StalkerPortalEndpoint.cleanPortalPath191(path)']
assert legacyendpoint['rules'][1][1]=='        mac = StalkerPortalEndpoint.formatMac191(mac) ?: return null'
legacytest='domain/src/test/kotlin/com/rabie/tv2/StalkerReconnectEndpointTest.kt'
assert base[legacytest].decode()==legacyendpoint['test_before']
pos=legacyendpoint['test_before'].rfind('}')
assert legacyendpoint['test_before'][:pos]+legacyendpoint['test']+legacyendpoint['test_before'][pos:]==legacyendpoint['test_after']==current[legacytest].decode()
assert current['domain/src/test/kotlin/com/rabie/tv2/LegacyStalkerReconnectEndpoint.kt']==base['domain/src/test/kotlin/com/rabie/tv2/LegacyStalkerReconnectEndpoint.kt']
assert sourcestate['session_before']==topupowner['session_after']
assert sourceState191(sourcestate['session_before'])==acceptedApi191(sourcestate['session_after'])==current[sessionpath].decode()
assert sourceState191(sourcestate['activity_before'])==pendingState191(sourcestate['activity_after'])==current[activitypath].decode()
assert sourcestate['domain_before'].replace('class StalkerSessionState191 {\n','class StalkerSessionState191 {\n'+sourcestate['storage']+'\n'+sourcestate['methods'],1)==sourcestate['domain_after']
assert ''.join(new for old,new in sourcestate['rules'])+'}\n' in sessionTest
for (name,field,typ,default),(old,new) in zip(sourcestate['fields'],sourcestate['rules']):
 assert old in base[activitypath].decode()
 assert ' = '+default in old
 assert new=='internal var '+name+': '+typ+'\n    get() = stalkerSessionState.'+field+'\n    set(value) { stalkerSessionState.'+field+' = value }\n'
 assert '    var '+field+': '+typ+' = '+default in sourcestate['storage']
assert 'clearAcceptedEndpoint191()\nultimate187Host?.cancel(); ultimate187Host = null' in sourcestate['session_after']
assert 'resetCatalogueHealth191()\nstalkerMoviePageState.reset191()' in sourcestate['session_after']
assert acceptedapi['before']==sourcestate['session_after']
assert acceptedApi191(acceptedapi['before'])==reconnectOwner191(acceptedapi['after'])==current[sessionpath].decode()
pos=acceptedapi['domain_before'].index('    /** Retire prior endpoint identity')
assert acceptedapi['domain_before'][:pos]+acceptedapi['method']+acceptedapi['domain_before'][pos:]==acceptedapi['domain_after']
assert acceptedapi['actual']==acceptedapi['new'].replace('MainActivity.','SourceStateScreen191.')
assert acceptedapi['frozen']==acceptedapi['old'].replace('MainActivity.','SourceStateScreen191.').replace('stalkerApi9(','frozenApi191(',1)
assert acceptedapi['actual'] in sessionTest and acceptedapi['frozen'] in sessionTest
assert acceptedapi['new']=='internal fun MainActivity.stalkerApi9(base: String? = stalkerBasePath): String =\n    stalkerSessionState.api191(base) { activeServerId }'
assert 'if (apiServer == activeServer() && apiRoot == base && apiMac == mac && acceptedApi.isNotEmpty())' in acceptedapi['method']
assert 'acceptedApi else StalkerApiUrl.endpoint(base)' in acceptedapi['method']
assert reconnectowner['session_before']==acceptedapi['after']
assert reconnectOwner191(reconnectowner['session_before'])==settingsOwner191(reconnectowner['session_after'])==current[sessionpath].decode()
expected=reconnectowner['domain_before'].replace(reconnectowner['old_method'],'',1)
pos=expected.index('    /** Resolve current accepted identity')
assert expected[:pos]+reconnectowner['method']+expected[pos:]==reconnectowner['domain_after']
expected=reconnectowner['old'].replace('com.rabie.tv2.domain.sources.StalkerSessionCoordinator.reconnect191(', 'stalkerSessionState.reconnect191(',1).replace('isServer = { isStalkerServer() }, reconnecting = { stalkerReconnectOnly },\n        base = { stalkerBasePath }, token = { stalkerToken },\n        clearToken = { stalkerToken = "" }, clearCache = { clearLinkCache() },','isServer = { isStalkerServer() }, clearCache = { clearLinkCache() },',1).replace(' },\n        failed = { stalkerReconnectOnly = false }',' }',1)
assert expected==reconnectowner['new']
for statement in ['if (!isServer()) return','if (reconnectOnly) return','if (!force && basePath.isNotEmpty() && token.isNotEmpty()) return','if (force) { token = ""; clearCache() }','connect()','} catch (_: Exception) { reconnectOnly = false }']:assert statement in reconnectowner['method']
assert reconnectPrepareTests191(reconnectowner['new_test']) in sessionTest
assert 'StalkerSessionCoordinator.reconnect191(' not in current[sessionpath].decode()
assert settingsowner['session_before']==reconnectowner['session_after']
assert settingsOwner191(settingsowner['session_before'])==handshakeOwner191(settingsowner['session_after'])==current[sessionpath].decode()
expected=settingsowner['domain_before'].replace(settingsowner['old_method'],'',1)
pos=expected.index('    /** Current session owns its reconnect decision')
assert expected[:pos]+settingsowner['method']+expected[pos:]==settingsowner['domain_after']
assert settingsowner['old']==settingspolicy['after']
expected=settingsowner['old'].replace('com.rabie.tv2.domain.sources.StalkerSessionCoordinator.settings191(','stalkerSessionState.settings191(',1).replace('        reconnectOnly = { stalkerReconnectOnly },\n        clearReconnect = { stalkerReconnectOnly = false },\n','',1)
assert expected==settingsowner['new']
assert settingsowner['prior_actual']==settingspolicy['actual_test']
assert settingsowner['actual']==settingsowner['new'].replace('MainActivity.','SessionWireScreen191.')
assert settingsowner['actual'] in sessionTest and settingsowner['new_test'] in sessionTest
assert 'if (reconnectOnly) { reconnectOnly = false; finishReconnect() }' in settingsowner['method']
assert 'request(settingsUrl, { complete() }, { complete() })' in settingsowner['method']
assert handshakeowner['session_before']==settingsowner['session_after']
assert handshakeOwner191(handshakeowner['session_before'])==flowOwner191(handshakeowner['session_after'])==current[sessionpath].decode()
expected=handshakeowner['domain_before'].replace(handshakeowner['old_method'],'',1)
pos=expected.index('    /** Read CURRENT reconnect flag')
expected=expected[:pos]+handshakeowner['method']+expected[pos:]
assert expected.replace(handshakeowner['old_comment'],handshakeowner['new_comment'],1)==handshakeowner['domain_after']
assert handshakeowner['method']==handshakeowner['old_method'].replace('readToken: (String) -> String?, acceptToken: (String) -> Unit,','readToken: (String) -> String?,',1).replace('acceptToken(token); profile()','acceptToken191(token); profile()',1)+'\n\n'
for old,new in handshakeowner['copies']:
 assert new==old.replace('com.rabie.tv2.domain.sources.StalkerSessionCoordinator.handshake191(','stalkerSessionState.handshake191(',1).replace('        acceptToken = { token -> stalkerSessionState.acceptToken191(token) },\n','',1)
 assert schedulingCopies191(limitCopies191(new)) in sessionTest
assert 'StalkerSessionCoordinator.handshake191(' not in current[sessionpath].decode()
assert flowowner['session_before']==handshakeowner['session_after']
assert flowOwner191(flowowner['session_before'])==retirement191(flowowner['session_after'])==current[sessionpath].decode()
expected=flowowner['domain_before'].replace(flowowner['old_companion'],'',1)
pos=expected.index('        fun handshake191(')
assert expected[:pos]+flowowner['methods']+'\n'+expected[pos:]==flowowner['domain_after']
assert flowowner['methods']==flowowner['old_companion'][flowowner['old_companion'].index('        fun <T>'):flowowner['old_companion'].rfind('\n    }')].replace('loading: () -> Unit, clearCredentials: () -> Unit, clearDebug: () -> Unit,','loading: () -> Unit, clearDebug: () -> Unit,',1).replace('            clearCredentials()','            clearCredentials191()',1)
assert 'companion object' not in current[sessiondomain].decode()
assert flowowner['prior_test']==profilepolicy['actual_test']
assert profileRetryCopies191(flowowner['actual_test']) in sessionTest
assert bootstrapPrepareTests191(flowowner['new_bootstrap_test'].replace('state.bootstrap191(online,offline,loading,debug,prepare,invalid,connect)','state.bootstrap191(online,offline,loading,debug,prepare,invalid,connect,{},{})',1)) in sessionTest
assert retirement['session_before']==flowowner['session_after']
assert retirement191(retirement['session_before'])==initialState191(retirement['session_after'])==current[sessionpath].decode()
assert retirement['domain_before'].replace(retirement['signature'],retirement['replacement'],1)==retirement['domain_after']
assert bootstrapPrepareTests191(retirement['test']) in sessionTest
assert 'clearAcceptedEndpoint191()\n            retireSource()\n            resetCatalogueHealth191()\n            resetPages()\n            if (!online())' in retirement['domain_after']
assert 'ultimate187Host?.cancel(); ultimate187Host = null\n        stalkerLiveLoading186.clear(); stalkerLiveLoaded186.clear(); stalkerLiveOwner186 = ""' in retirement['new']
assert 'resetPages = { stalkerMoviePageState.reset191(); stalkerSeriesPageState.reset191() }' in retirement['new']
assert initialstate['session_before']==retirement['session_after']
assert initialState191(initialstate['session_before'])==transportOwner191(initialstate['session_after'])==current[sessionpath].decode()
pos=initialstate['domain_before'].index('    /** Reconnect-only ordered transition')
assert initialstate['domain_before'][:pos]+initialstate['method']+initialstate['domain_before'][pos:]==initialstate['domain_after']
assert initialstate['old']=='var finalBase: String = base; var finalMac: String = mac; stalkerSessionState.configureEndpoint191(base, mac); stalkerSessionState.configureHeaders191(host, finalBase); performHandshake(finalBase, finalMac, 0);'
assert initialstate['new']=='stalkerSessionState.prepareInitial191(base, mac, host); performHandshake(base, mac, 0);'
assert initialstate['method'].index('configureEndpoint191(base, address)')<initialstate['method'].index('configureHeaders191(host, base)')
assert 'clear()' not in initialstate['method'] and 'reconnectOnly =' not in initialstate['method']
assert initialstate['test'] in sessionTest
assert transportowner['session_before']==initialstate['session_after']
assert transportOwner191(transportowner['session_before'])==transportowner['session_after']==current[sessionpath].decode()
catfile='app/src/main/java/com/rabie/tv2/features/sources/MainStalkerCatalogue.kt'
assert transportowner['catalogue_before'].replace(transportowner['method'],'',1)==transportowner['catalogue_after']==current[catfile].decode()
assert transportowner['method'].count('internal fun MainActivity.legacyStalkerText191')==1
assert sessionwire['factory_after'] in transportowner['method']
assert 'internal fun MainActivity.legacyStalkerText191(' not in current[catfile].decode()
assert current[sessionpath].decode().count('internal fun MainActivity.legacyStalkerText191(')==1
# Independent post-refactor syntax-token/import audit: virtual historical view above is valid ONLY after these checks.
importtoken=re.compile(r'"""[\s\S]*?"""|"(?:\\.|[^"\\])*"|\'(?:\\.|[^\'\\])*\'|/\*[\s\S]*?\*/|//[^\n]*|[^\s]')
def executableTokens191(text):return [m.group() for m in importtoken.finditer(text) if not m.group().startswith('//') and not m.group().startswith('/*')]
assert executableTokens191(adaptercleanup['before'][len(adaptercleanup['before_header']):])==executableTokens191(pendingdirect['session_before'][len(adaptercleanup['after_header']):])
importsBefore=set(re.findall(r'import\s+([^;\n]+)',adaptercleanup['before_header']))
importsAfter=set(re.findall(r'import\s+([^;\n]+)',adaptercleanup['after_header']))
assert importsAfter=={'android.net.Uri','android.widget.Toast','androidx.appcompat.app.AlertDialog','com.rabie.tv2.MainActivity.Server','java.util.HashMap'}
assert 'android.widget.*' in importsBefore and 'java.util.*' in importsBefore
assert {'android.net.Uri','androidx.appcompat.app.AlertDialog','com.rabie.tv2.MainActivity.Server'}<=importsBefore
assert pendingState191(pendingstate['activity_before'])==pendingDirectActivity191(pendingstate['activity_after'])==current[activitypath].decode()
assert pendingstate['domain_before'].replace('class StalkerSessionState191 {\n','class StalkerSessionState191 {\n'+pendingstate['field'],1)==pendingstate['domain_after']
assert pendingstate['old']=='internal var loadingCounter: AtomicInteger = AtomicInteger(0)'
assert pendingstate['new']=='internal var loadingCounter: AtomicInteger\n    get() = stalkerSessionState.pendingContent\n    set(value) { stalkerSessionState.pendingContent = value }'
assert pendingstate['fixture']==pendingstate['new'].replace('AtomicInteger','java.util.concurrent.atomic.AtomicInteger')
assert pendingstate['fixture'] not in sessionTest
assert pendingstate['test'].replace('screen.loadingCounter','screen.stalkerSessionState.pendingContent').replace('other.loadingCounter','other.stalkerSessionState.pendingContent') in sessionTest
assert 'var pendingContent: java.util.concurrent.atomic.AtomicInteger = java.util.concurrent.atomic.AtomicInteger(0)' in pendingstate['field']
assert pendingdirect['activity_before']==pendingstate['activity_after']
assert pendingDirectActivity191(pendingdirect['activity_before'])==limitActivity191(pendingdirect['activity_after'])==current[activitypath].decode()
assert 'loadingCounter' not in pendingdirect['activity_after']
assert 'loadingCounter' not in actualSession191
assert pendingdirect['test_after']==current['app/src/test/java/com/rabie/tv2/StalkerCategoryRepositoryTest.kt'].decode()
expected=pendingDirectCopies191(pendingdirect['test_before'])
line='    val loadingCounter=AtomicInteger(0);var loadedThisSession=false'
assert expected.replace(line,line+'\n    val stalkerSessionState=com.rabie.tv2.domain.sources.StalkerSessionState191().apply {pendingContent=loadingCounter}',1)==pendingdirect['test_after']
assert limitproof['activity_before']==pendingdirect['activity_after']
assert limitActivity191(limitproof['activity_before'])==apiAliasesActivity191(limitproof['activity_after'])==current[activitypath].decode()
assert limitproof['domain_before'].replace('class StalkerSessionState191 {\n','class StalkerSessionState191 {\n'+limitproof['field'],1)==limitproof['domain_after']
assert limitproof['removed']=='internal var MAX_RETRIES: Int = 3\n'
assert limitproof['old']=='base, attempt, MAX_RETRIES,' and limitproof['new']=='base, attempt, stalkerSessionState.maxRetries,'
assert limitproof['field']=='    var maxRetries: Int = 3\n'
assert 'MAX_RETRIES' not in actualSession191 and 'MAX_RETRIES' not in current[activitypath].decode()
assert limitproof['test'] in sessionTest
assert apialiases['activity_before']==limitproof['activity_after']
assert apiAliasesActivity191(apialiases['activity_before'])==healthAliasesActivity191(apialiases['activity_after'])==current[activitypath].decode()
refreshfile='app/src/main/java/com/rabie/tv2/features/catalogue/MainRefresh.kt'
assert base[refreshfile].decode()==apialiases['refresh_before']
expected=apialiases['refresh_before']
for old,new in apialiases['mapping'].items():
 assert len(re.findall(r'\b'+old+r'\b',expected))==2
 expected=re.sub(r'\b'+old+r'\b',new,expected)
assert expected==apialiases['refresh_after']
assert healthAliasesRefresh191(expected)==current[refreshfile].decode()
assert apialiases['test'] in sessionTest
for old,new in apialiases['mapping'].items():
 assert old not in current[activitypath].decode() and old not in current[refreshfile].decode()
assert apialiases['removed']==[new for old,new in sourcestate['rules'][:4]]
for key in ['capture','restore']:
 assert apialiases[key] in apialiases['refresh_before']
 expected=apialiases[key]
 for old,new in apialiases['mapping'].items():expected=re.sub(r'\b'+old+r'\b',new,expected)
 expected=expected.replace('stalkerSessionState.','screen.stalkerSessionState.')
 assert expected==apialiases['actual_'+key] and expected in sessionTest
 expected=apialiases[key]
 for old in apialiases['mapping']:expected=re.sub(r'\b'+old+r'\b','screen.'+old,expected)
 assert expected==apialiases['frozen_'+key] and expected in sessionTest
assert healthaliases['activity_before']==apialiases['activity_after']
assert healthAliasesActivity191(healthaliases['activity_before'])==healthaliases['activity_after']==current[activitypath].decode()
assert healthaliases['refresh_before']==apialiases['refresh_after']
assert healthAliasesRefresh191(healthaliases['refresh_before'])==healthaliases['refresh_after']==current[refreshfile].decode()
assert healthaliases['removed']==[new for old,new in sourcestate['rules'][4:]]
assert healthaliases['condition'] in healthaliases['refresh_before']
assert healthAliasesRefresh191(healthaliases['condition'])==healthaliases['direct_condition']
assert healthaliases['actual']==healthaliases['direct_condition'].replace('isStalkerServer()','macSource').replace('stalkerSessionState.','screen.stalkerSessionState.')
assert healthaliases['actual'] in sessionTest and healthaliases['frozen'] in sessionTest and healthaliases['test'] in sessionTest
for name in healthaliases['mapping']:
 assert name not in current[activitypath].decode() and name not in current[refreshfile].decode()
interleaving=json.loads((r/'session-interleaving191-proof.json').read_text())
assert interleaving['test'] in sessionTest
pos=interleaving['test_before'].index('    private class Port')
assert interleaving['test_before'][:pos]+interleaving['test']+interleaving['test_before'][pos:]==interleaving['test_after']
assert interleaving['scenarios']==16
# Keep required compatibility accessors: consumers include protected receiver/player code, not duplicate backing state.
for name in ['stalkerToken','stalkerCookie','stalkerHeaders','stalkerBasePath','stalkerMac','stalkerReconnectOnly']:
 assert re.search(r'\binternal var '+name+r'\b',current[activitypath].decode())
assert scheduling['domain_before'].replace(scheduling['old_method'],scheduling['new_method'],1)==scheduling['domain_after']
expected=scheduling['old_method'].replace('attempt: Int, maxRetries: Int,','attempt: Int,',1).replace('profile: () -> Unit, retry: () -> Unit, failed: () -> Unit)','profile: () -> Unit, later: (Long, () -> Unit) -> Unit, failed: () -> Unit)',1).replace('            if (attempt >= maxRetries)','            val retry = { later(500L) { handshake191(base, attempt + 1, request, readToken, profile, later, failed) } }\n            if (attempt >= maxRetries)',1)
assert expected==scheduling['new_method']
for index,(old,new) in enumerate(scheduling['copies']):
 expected=old
 for previous,replacement in scheduling['rules']:expected=expected.replace(previous,replacement,1)
 if index==1:expected=expected.replace(*scheduling['listener_boundary_seam'],1)
 assert expected==new and pipelineCopies191(new) in sessionTest
assert scheduling['test'].replace('{null},{fail("profile")},','{null},{_,_,_->fail("profile")},{},{},',1) in sessionTest
assert profileretry['domain_before'].replace(profileretry['old_method'],profileretry['new_method'],1)==profileretry['domain_after']
assert profileretry['new_method']==profileretry['old_method'].replace('retry: (Int) -> Unit, settings: () -> Unit)','settings: () -> Unit)',1).replace('retry(attempt + 1)','profile191(base, attempt + 1, request, settings)',1)
assert profileretry['prior_test']==flowowner['actual_test']
assert profileretry['actual_test']==profileretry['prior_test'].replace(profileretry['removed'],'',1)
assert profileretry['actual_test'] in sessionTest and profileretry['test'] in sessionTest
assert profileretry['removed']=='        retry = { next -> fetchStalkerProfile(base, mac, next) },\n'
assert pipeline['domain_before'].replace(pipeline['old_method'],pipeline['new_method'],1)==pipeline['domain_after']
expected=pipeline['old_method']
for old,new in pipeline['rules']:expected=expected.replace(old,new,1)
assert expected==pipeline['new_method']
expected=pipeline['new'].replace('MainActivity.','SessionWireScreen191.')
expected=re.sub(r'Toast\.makeText\(this,\s*"❌ فشل الاتصال"\s*, Toast.LENGTH_LONG\)\.show\(\)','notice191()',expected)
assert executableTokens191(expected)==executableTokens191(pipeline['copies'][0][1])
expected=pipeline['copies'][1][0].replace('        profile = { fetchStalkerProfile(base, mac, 0) },','        requestSession = { _, _, _ -> fetchStalkerProfile(base, mac, 0) },\n        finishReconnect = { error("listener boundary") }, content = { error("listener boundary") },',1)
assert expected==pipeline['copies'][1][1]
for old,new in pipeline['copies']:assert new in sessionTest
assert pipeline['test'] in sessionTest
assert 'internal fun MainActivity.fetchStalkerProfile' not in actualSession191
assert 'internal fun MainActivity.fetchStalkerSettings' not in actualSession191
assert reconnectprepare['domain_before'].replace(reconnectprepare['signature'],reconnectprepare['replacement'],1).replace(reconnectprepare['body'],reconnectprepare['body_after'],1)==reconnectprepare['domain_after']
expected=reconnectprepare['old'].replace('connect = connect@{','prepare = prepare@{',1).replace('return@connect','return@prepare null').replace(reconnectprepare['tail'],'endpoint\n     },\n        start = { base, mac -> performHandshake(base, mac, 0) }',1)
assert expected==reconnectprepare['new']
assert 'val endpoint = prepare() ?: return\n            prepareReconnect191(endpoint.base, endpoint.mac, endpoint.host)\n            start(endpoint.base, endpoint.mac)' in reconnectprepare['body_after']
assert reconnectprepare['test'] in sessionTest
expected=bootstrapprepare['domain_before']
for old,new in bootstrapprepare['rules']:expected=expected.replace(old,new,1)
assert expected==bootstrapprepare['domain_after']
assert bootstrapprepare['new']=='    connect = { base, mac -> performHandshake(base, mac, 0) }'
assert 'stalkerSessionState.prepareInitial191(base, mac, host);' in bootstrapprepare['old']
for old,new in bootstrapprepare['copies']:
 expected=old.replace('"endpoint"','com.rabie.tv2.domain.sources.StalkerPortalEndpoint.Endpoint("endpoint","host","mac")').replace('value:String->step("connect:"+value,9)','value:String,_:String->step("connect:"+value,9)').replace('val value:String','val value:com.rabie.tv2.domain.sources.StalkerPortalEndpoint.Endpoint').replace('                            connect(value)','                            state.prepareInitial191(value.base,value.mac,value.host)\n                            connect(value.base,value.mac)').replace('{events.add("connect")}','{_,_->events.add("connect")}').replace('connect={_:String->','connect={_:String,_:String->').replace('                            connect(endpoint)','                            state.prepareInitial191(endpoint.base,endpoint.mac,endpoint.host)\n                            connect(endpoint.base,endpoint.mac)')
 assert expected==new and new in sessionTest
assert bootstrapprepare['test'] in sessionTest
bootstrapinterleaving=json.loads((r/'bootstrap-reconnect-interleaving191-proof.json').read_text())
assert bootstrapinterleaving['test'] in sessionTest
assert bootstrapinterleaving['scenarios']==16 and not bootstrapinterleaving['production_changed']
# Pinned63 SHA manifest proves this increment does not edit production.
assert bootstrapinterleaving['reference_commit']=='8d4d2e19e5147a54e77f0e5667ac581aab6f9832'
for name,sha in bootstrapinterleaving['production_sha256'].items():
 actual=(root/name).read_bytes()
 if name==sessiondomain:actual=headerowner['domain_before'].encode()
 if name==sessionpath:actual=headerowner['session_before'].encode()
 if name==cacheapp:actual=cacherestore['app_before'].encode()
 if name==cachedomain:actual=cacherestore['domain_before'].encode()
 if name==savedomain:actual=cachesave['domain_before'].encode()
 if name==refreshActivityPath191:actual=refreshowner['activity_before'].encode()
 if name==refreshPath191:actual=refreshowner['refresh_before'].encode()
 assert hashlib.sha256(actual).hexdigest()==sha,name
assert headerowner['domain_before'].replace(headerowner['marker'],headerowner['method']+headerowner['marker'],1)==headerowner['domain_after']
assert headerowner['method']=='''    /** Fresh request-use snapshot; read cookie AFTER copying current headers, not at dispatch. */
    fun requestHeaders191(): MutableMap<String, String> =
        HashMap(headers).also { it["Cookie"] = cookie }

'''
assert headerowner['new'] in sessionTest and headerowner['test'] in sessionTest
assert cacherestore['app_before']==base[cacheapp].decode()
assert cacherestore['domain_before']==base[cachedomain].decode()
assert cacherestore['app_before'].replace(cacherestore['old'],cacherestore['new'],1)==cachesave['app_before']==cacherestore['app_after']
assert cacherestore['domain_before'].replace(cacherestore['marker'],cacherestore['method']+cacherestore['marker'],1)==current[cachedomain].decode()==cacherestore['domain_after']
assert base[cachetest].decode().replace('    private class Codec',cacherestore['test']+cachesave['test']+cachelife['test']+'    private class Codec',1)==current[cachetest].decode()
# Source-copy proof of all concrete port effects, not a test-only alternate adapter.
adapter=cacherestore['new']
for text in ['synchronized(database) { database.addAll(entries) }','databaseSnapshot136()',
 'get() = isKidsMode','isAdultContent(entry)','deletedGroups.contains(entry.g)','getT(entry)',
 'movie.getOrPut(entry.g) { java.util.Collections.synchronizedList(ArrayList<Ch>()) }.add(entry)',
 'series.getOrPut(entry.g) { java.util.Collections.synchronizedList(ArrayList<Ch>()) }.add(entry)',
 'live.getOrPut(entry.g) { java.util.Collections.synchronizedList(ArrayList<Ch>()) }.add(entry)',
 'stalkerMovieCategories = value','stalkerSeriesCategories = value','stalkerGenres = value',
 'xtLiveCats = value','xtVodCats = value','xtSeriesCats = value','!database.isEmpty()']:
 assert text in adapter,text
assert 'catch' not in cacherestore['method'].split('fun restore191',1)[1]
assert cacherestore['method'].index('val stm =')<cacherestore['method'].index('port.clearDatabase()')
assert cacherestore['method'].index('port.deleted(entry)')<cacherestore['method'].index('port.kidsMode && port.adult(entry)')<cacherestore['method'].index('port.deletedGroup(entry)')<cacherestore['method'].index('port.type(entry)')
expected=cacherestore['old']
for old,new in cacherestore['algorithm_rules']:expected=expected.replace(old,new)
actual=cacherestore['method'].split('fun restore191(port: RestorePort<T>): Boolean {',1)[1].split('\n    }\n\n    interface RestorePort',1)[0]
assert [t for t in executableTokens191(expected) if t!=';']==[t for t in executableTokens191(actual) if t!=';']
assert cachesave['app_before'].replace(cachesave['old'],cachesave['new'],1)==cachelife['app_before']==cachesave['app_after']
assert cachesave['domain_before']==base[savedomain].decode()
expected=cachesave['domain_before'];pos=expected.rfind('\n}')
expected=expected[:pos]+cachesave['addition']+expected[pos:]
expected=expected.replace('/** File/storage boundary; adapters still own filtering, category application and preferences. */','/** Storage boundary and save sequencing; snapshots own restoration policy, adapters own platform effects. */',1)
assert expected==cachelife['domain_before']==cachesave['domain_after']
# Exact category capture and locked chunk body moved, not rewritten.
def tokensWithoutSemicolon191(text):return [t for t in executableTokens191(text) if t!=';']
assert tokensWithoutSemicolon191(cachesave['capture'])==tokensWithoutSemicolon191(cachesave['new'].split('override fun categories():',1)[1].split('{',1)[1].split('return categories',1)[0])
chunk=cachesave['new'].split('override fun chunk(start: Int, count: Int): MutableList<Ch> {',1)[1].split('override val preferencesReady',1)[0].rsplit('}',1)[0]
assert tokensWithoutSemicolon191(cachesave['chunk'].replace('\n    chunk','\n    return chunk',1))==tokensWithoutSemicolon191(chunk)
for text in ['get() = refreshActive151','get() = activeServerId','get() = isInit_cachePref',
 'cachePref.edit().putLong(      "cache_time_"       + cacheId, System.currentTimeMillis()).apply()',
 'addDebug(      "SmartCache saved: "       + database.size +       " items"      )',
 'addDebug(      "SmartCache save error: "       + error.message)']:
 assert text in cachesave['new'],text
expected='''            if (port.refreshing) return
            try {
                val cacheId = if (port.serverId.isEmpty()) "default" else port.serverId
                val categories = port.categories()
                port.repository().save(port.serverId, { start, count -> port.chunk(start, count) }, categories)
                if (port.preferencesReady) port.markSaved(cacheId)
                port.saved()
            } catch (error: Throwable) { port.failed(error) }'''
assert expected in cachesave['addition']
old=cachesave['old'];expected=old[old.index('{')+1:old.rfind('}')]
for before,after in cachesave['policy_rules']:
 assert expected.count(before)==1
 expected=expected.replace(before,after,1)
actual=cachesave['addition'].split('fun <T> save191(port: SavePort<T>) {',1)[1].rsplit('\n        }',1)[0]
assert tokensWithoutSemicolon191(expected)==tokensWithoutSemicolon191(actual)
expected=cachelife['app_before'].replace(cachelife['old'],cachelife['new'],1).replace(cachelife['oldtail'],cachelife['newtail'],1)
assert expected==current[cacheapp].decode()==cachelife['app_after']
pos=cachelife['domain_before'].index('        /** Original screen policy:')
assert cachelife['domain_before'][:pos]+cachelife['addition']+cachelife['domain_before'][pos:]==current[savedomain].decode()==cachelife['domain_after']
# Restoration adapter is identical; only now supplied after a successful load through a lambda.
restore=cachelife['new'].split('restore = { restoredCache ->',1)[1].split('\n        },\n        failed =',1)[0]
assert tokensWithoutSemicolon191(restore)==tokensWithoutSemicolon191(cachelife['restore'])
assert cachelife['restore']=='restoredCache.restore191('+cacherestore['new'].split('return restoredCache.restore191(',1)[1]
for text in ['fresh = { stalkerIndexFresh9() }','repository = { smartCacheRepository() }',
 'serverId = { activeServerId }','ttlMillis = { SMART_CACHE_TTL }',
 'onReadError = { addDebug("SmartCache stream error: " + it.message) }',
 'onOversized = { addDebug("SmartCache: file too large, deleted") }',
 'failed = { error -> addDebug(      "SmartCache load error: "       + error.message) }',
 'preferencesReady = { isInit_cachePref }',
 'removeTimestamp = { cacheId -> cachePref.edit().remove("cache_time_" + cacheId).apply() }']:
 assert text in cachelife['new'],text
for text in ['isStalker = { isStalkerServer() }',
 'readTimestamp = { settingsPref.getLong("stalker_index_time_" + activeServerId, 0L) }',
 'nowMillis = { System.currentTimeMillis() }, ttlMillis = { SMART_CACHE_TTL }']:
 assert text in cachelife['newtail'],text
assert cachelife['addition'].count('catch (error: Throwable)')==1
assert cachelife['addition'].count('catch (_: Exception)')==2
assert 'val cacheId = serverId().ifEmpty { "default" }' in cachelife['addition']
assert 'return age >= 0 && age < ttlMillis()' in cachelife['addition']
def functionBody191(text,signature):
 pos=text.index(signature);start=text.index('{',pos);depth=1;i=start+1
 while depth:
  if text[i]=='{':depth+=1
  if text[i]=='}':depth-=1
  i+=1
 return text[start+1:i-1]
for signature,oldtext,newsig,rulekey in [
 ('internal fun MainActivity.loadSmartCache()',cachelife['old'],'fun <T> load191','load_rules'),
 ('fun MainActivity.deleteSmartCacheFile()',cachelife['old'],'fun <T> delete191','delete_rules'),
 ('internal fun MainActivity.isSmartCacheValid()',cachelife['oldtail'],'fun <T> valid191','valid_rules'),
 ('private fun MainActivity.stalkerIndexFresh9()',cachelife['oldtail'],'fun indexFresh191','fresh_rules')]:
 expected=functionBody191(oldtext,signature)
 for old,new in cachelife[rulekey]:
  assert expected.count(old)==1,(rulekey,old)
  expected=expected.replace(old,new,1)
 actual=functionBody191(cachelife['addition'],newsig)
 assert tokensWithoutSemicolon191(expected)==tokensWithoutSemicolon191(actual),rulekey
# Entire platform success/failure effect blocks remain executable-token identical.
actual=refreshowner['new'].split('succeeded = {',1)[1].split('\n        },',1)[0]
assert tokensWithoutSemicolon191(actual)==tokensWithoutSemicolon191(refreshowner['success_effects'])
actual=refreshowner['new'].split('failed = { rollback ->',1)[1].rsplit('\n        }',1)[0]
assert tokensWithoutSemicolon191(actual)==tokensWithoutSemicolon191(refreshowner['failure_effects'])
assert refreshowner['code'].count('catch')==1  # comment only; no runtime catch or changed failure boundary
assert not re.search(r'catch\s*\(',refreshowner['code'])
for name,typ,field in [('refreshActive151','Boolean','active'),('refreshGeneration151','Int','generation')]:
 assert 'internal var '+name+': '+typ+'\n    get() = catalogueRefreshState191.'+field+'\n    set(value) { catalogueRefreshState191.'+field+' = value }' in refreshowner['fieldsnew']
assert refreshowner['panelnew']=='internal val catalogueRefreshState191 = com.rabie.tv2.domain.catalogue.CatalogueRefreshState191()'
for old,new in refreshowner['direct'].items():
 assert not re.search(r'\b'+old+r'\b',refreshowner['activity_after'])
 assert not re.search(r'\b'+old+r'\b',refreshowner['refresh_after'])
expected=functionBody191(refreshowner['old'],'internal fun MainActivity.finishRefresh151')
for old,new in refreshowner['finish_rules']:
 assert old in expected,old
 expected=expected.replace(old,new)
assert tokensWithoutSemicolon191(expected)==tokensWithoutSemicolon191(functionBody191(refreshowner['code'],'fun finish191'))
expected=refreshowner['part'].replace('request.hasHadResponseDelivered()','delivered()').replace('finishRefresh151(','finish(').replace('refreshDone151','done').replace('refreshExpected151','expected').replace('database.isNotEmpty()','hasDatabase()')
assert tokensWithoutSemicolon191(expected[expected.index('{')+1:expected.rfind('}')])==tokensWithoutSemicolon191(functionBody191(refreshowner['code'],'fun recordPart191').strip()[functionBody191(refreshowner['code'],'fun recordPart191').strip().index('{')+1:functionBody191(refreshowner['code'],'fun recordPart191').strip().rfind('}')])
expected=refreshsnapshot['domain_before'];pos=expected.index('    fun valid191')
expected=expected[:pos]+refreshsnapshot['addition']+expected[pos:]
expected=expected.replace('Platform effects and rollback contents remain supplied by the caller. No new leases or catches.','Platform effects remain supplied by the caller. No new leases or catches.',1)
assert expected==refreshsnapshot['domain_after']
expected=functionBody191(refreshsnapshot['helper'],'internal fun <K,V> MainActivity.snapshotMap151')
assert tokensWithoutSemicolon191(expected)==tokensWithoutSemicolon191(functionBody191(refreshsnapshot['addition'],'fun <K, V> snapshotMap191'))
for text in ['database = { database }','snapshotDatabase = { databaseSnapshot136() }',
 'live = { live }, movie = { movie }, series = { series }','snapshotGroups = { catalogueSnapshot136(it) }']:
 assert text in refreshsnapshot['capture_new'],text
assert refreshsnapshot['maps'].replace('snapshotMap151(','catalogueRefreshState191.snapshotMap191(') in refreshsnapshot['capture_new']
assert refreshsnapshot['restore_new']=='        restoreCatalogue();'
assert 'snapshotMap151' not in refreshsnapshot['refresh_after']
assert not re.search(r'catch\s*\(',refreshsnapshot['addition'])
expected=refreshsnapshot['capture']
for old,new in refreshsnapshot['capture_rules']:
 assert expected.count(old)==1
 expected=expected.replace(old,new,1)
body=functionBody191(refreshsnapshot['addition'],'fun <T> captureCatalogue191')
assert tokensWithoutSemicolon191(expected)==tokensWithoutSemicolon191(body.split('return {',1)[0])
expected=refreshsnapshot['restore']
for name in ['database','live','movie','series']:expected=re.sub(r'\b'+name+r'\b',name+'()',expected)
actual=body.split('return {',1)[1].rsplit('}',1)[0]
assert tokensWithoutSemicolon191(expected)==tokensWithoutSemicolon191(actual)
assert sessionrollback['domain_before'].replace(sessionrollback['marker'],sessionrollback['method']+sessionrollback['marker'],1)==sessionrollback['domain_after']
assert sessionrollback['test_before'].replace('    private class Port',sessionrollback['test']+'    private class Port',1)==sessionrollback['test_after']
assert sessionrollback['test_after']==sessionTest
body=functionBody191(sessionrollback['method'],'fun captureRefreshRollback191')
for key,actual in [('capture',body.split('return {',1)[0]),('restore',body.split('return {',1)[1].rsplit('}',1)[0])]:
 expected=sessionrollback[key].replace('stalkerSessionState.','')
 for old,new in [('stalkerToken','token'),('stalkerCookie','cookie'),('stalkerBasePath','basePath'),('stalkerMac','mac'),('stalkerHeaders','headers')]:expected=re.sub(r'\b'+old+r'\b',new,expected)
 assert tokensWithoutSemicolon191(expected)==tokensWithoutSemicolon191(actual),key
assert sessionrollback['capture_new']=='    val restoreStalkerSession = stalkerSessionState.captureRefreshRollback191()'
assert sessionrollback['restore_new']=='        restoreStalkerSession()'
assert not re.search(r'catch\s*\(|data class|toString\s*\(|println\s*\(',body)
# Verify transaction extraction against the previous screen statements, not only the proof files.
oldTransaction191=transaction['old']
assert oldTransaction191.startswith('    val oldServers=getServersList()\n    val pageEpochKey = "stalker_page_epoch_" + activeServerId\n    val oldPageEpoch = settingsPref.getLong(pageEpochKey, 0L)\n    val indexTimeKey = "stalker_index_time_" + activeServerId\n    val oldIndexTime = settingsPref.getLong(indexTimeKey, 0L)\n')
assert 'val restoreStalkerSession = stalkerSessionState.captureRefreshRollback191()' in oldTransaction191
catalogueCapture191=oldTransaction191.split('    val restoreCatalogue = ',1)[1].split('    catalogueRefreshState191.rollback=',1)[0].strip()
assert 'captureCatalogue = { '+catalogueCapture191+' }' in transaction['new']
assert 'val oldXtHost=xtreamHost;val oldXtUser=xtreamUsername;val oldXtPass=xtreamPassword' in transaction['new']
assert 'val restore: () -> Unit = { xtreamHost=oldXtHost;xtreamUsername=oldXtUser;xtreamPassword=oldXtPass }' in transaction['new']
oldCapture191=oldTransaction191.split('    val restoreCatalogue = ',1)[0]
oldCapture191=oldCapture191.replace('getServersList()','readServers()').replace('activeServerId','activeServer()').replace('settingsPref.getLong(pageEpochKey, 0L)','readLong(pageEpochKey)').replace('settingsPref.getLong(indexTimeKey, 0L)','readLong(indexTimeKey)').replace('val restoreStalkerSession = stalkerSessionState.captureRefreshRollback191()','val restoreSession = captureSession()').replace('val oldXtHost=xtreamHost;val oldXtUser=xtreamUsername;val oldXtPass=xtreamPassword','val restoreXtream = captureXtream()')
oldCapture191+='val restoreCatalogue = captureCatalogue()'
actualCapture191=functionBody191(transaction['method'],'fun <S> captureRollback191').split('rollback = {',1)[0]
assert tokensWithoutSemicolon191(oldCapture191)==tokensWithoutSemicolon191(actualCapture191)
expectedUndo191=oldTransaction191.split('catalogueRefreshState191.rollback={',1)[1].rsplit('}',1)[0]
expectedUndo191=expectedUndo191.replace('saveServersList(oldServers)','saveServers(oldServers)').replace('settingsPref.edit().putLong(pageEpochKey, oldPageEpoch).putLong(indexTimeKey, oldIndexTime).apply()','restoreTimes(pageEpochKey, oldPageEpoch, indexTimeKey, oldIndexTime)').replace('restoreStalkerSession()','restoreSession()').replace('xtreamHost=oldXtHost;xtreamUsername=oldXtUser;xtreamPassword=oldXtPass','restoreXtream()')
actualUndo191=transaction['method'].split('rollback = {',1)[1].split('        }',1)[0]
assert tokensWithoutSemicolon191(expectedUndo191)==tokensWithoutSemicolon191(actualUndo191)
assert 'readServers = { getServersList() }, activeServer = { activeServerId }' in transaction['new']
assert 'readLong = { settingsPref.getLong(it, 0L) }' in transaction['new']
assert 'saveServers = { saveServersList(it) }' in transaction['new']
assert 'settingsPref.edit().putLong(pageKey, pageTime).putLong(indexKey, indexTime).apply()' in transaction['new']
assert 'captureSession = { stalkerSessionState.captureRefreshRollback191() }' in transaction['new']
assert not re.search(r'catch\s*\(|data class|println\s*\(',functionBody191(transaction['method'],'fun <S> captureRollback191'))
report={'cache_save_policy_original_order_and_effects_verified':True,'cache_restoration_algorithm_matches_original_after_explicit_effect_substitutions':True,'cache_port_concrete_effects_verified':True,'direct_state_access_only_in_session':True,'legacy_page_aliases_removed':True,'episode_sender_callback_and_distinct_headers_verified':True,'series_single_response_repository_and_test_adapter_verified':True,'transport_callback_and_url_relocation_verified':list(transportproof),'paging_adapter_test_copy_matches_production':True,'unchanged_category_functions':unchanged_category_functions,'category_request_skeletons_unchanged':protected_categories,'protected_series_functions':protected,'baseline':'delivered191 e81684de4bac49c06df599b1a4270d8ddaab6881','changed':changed,'added_files':added,'deleted_files':deleted,'version_and_app_build_configuration_unchanged':True,'parser_body_verbatim_after_method_rename':True,'protected_paths_byte_identical':['features/cast','features/dlna','features/playback','features/offline','MainStalker.kt','MainStalkerLiveGroups.kt','MainXtream.kt','MainM3u.kt','resources','manifest'],'scope':'Parsing delegation plus episode/season mapper ports; paging policy delegated to unchanged existing domain coordinator; five request senders now delegate unchanged existing Volley transport with the same GET/queue/tag/300000ms/one retry/lazyheaders; no session/receiver/player behaviour edits. Non-refactored series callbacks compared verbatim. Static scope check is not device acceptance.'}
(r/'scope-verification.json').write_text(json.dumps(report,indent=2));print(json.dumps(report,indent=2))
