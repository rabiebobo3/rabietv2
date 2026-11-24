# v161 DLNAcontrol diagnostic trial — BUILT NOT PUBLISHED
User asks solution after confirmed LIVE+VOD failure, screenshot SetAVTransportURI code0, coldstartDLNAonlystillfails. No provenrootcause;do not claim video fixed.

New161 limited transporthelper+MainDlna.dlnaPost/toast+version only. Preserves Chromecast160,DLNAdiscovery,proxy,source selection/retry order,localplayer/rescue/UI resources. Captures HTTPstatus,allowlistedexception,UPnPfault includingnamespace;rejectsSOAPfaultHTTP200;bounded32KiBread;UTF8fixedContentLength;noPOSTredirectGET. Zero-defaulttoast replaced by actualdiagnostic;noURLs/credentials/rawresponseslogged. v161for nextdevice diagnostic NOTguaranteedfix.

151tests0failure/errors inclloopbackSOAPfixture;buildsuccess;samesigner. Full160backupverifiedbeforeedits. Public remains160;publication needs explicitapproval. APK .cache/trial161/RabieTV2-v161-LiveCast.apk (historicalfilenameonly;actualversion7.9DLNAcontrol);source .cache/frozen161-source.zip. python3 deliverables/restore_dlna161.py [--source];both executed exacthashverified. Persisteddeltas. Working .cache/tv2-dlna161.

Historical investigation notes below superseded where says no161edits/build:

# DLNA failure reported after PUBLIC160; investigation only, no161edit/build/publication
User says device appears/connects but no picture. Prior160optimizedNovaCast earlyreturn.
MainDlna and DlnaCastService159/160byteidentical, not sufficient to exclude shared-state regression.
Code findings:DLNA UI/quick/manual paths send currentCh.u, not Nova resolved/prepared URL. dlnaSend does not stopCastProxyService or detach activeCastsession/localplayer. Under160fastpath player retains previousURI; blindly using ExoURI forDLNA is unsafe. DLNA sends SetAVTransportURI/Play then stopstrying on HTTP2xx, which does NOTprovepicture; GetTransportStatePLAYING also not decoder/pictureproof.
Hypotheses,notconfirmed: concurrentactiveCast/proxyconsumes upstreamslot/receiver route; stale/originalportalURL; codec/network/provider. Need user coldstartDLNAonly withoutCast (no data wipe/reinstall) and whether liveonly/VOD too before selectingboundedfix. No161codeedits/publication.

## Latest user isolation result
User stoppedCast,exited app,retestedDLNA:deviceconnectsbutnopic. Do not repeatcoldstarttest or treatactiveCastasprovenrootcause. StillunknownwhetherLIVEonlyorVODalso,localplayerworks,receivererror/status. No161edits yet.
## Verified code defects/limits, not confirmed regression cause
NovaMACcreate_link extracts realCmd, caches and builds candidate URLs without assigningcurrentCh.u. DLNAsendreceivescurrentCh.u fromallUIpaths. DLNA's raw/HLS activityproxyonlysetsLavfUA,noMACheaders;directreceivercannotinheritphonecredentials. Existing156too,notnew160proof. DLNAacceptsSetURI/PlayHTTP2xxwithoutcheckingmediabytes. No network/deviceerrorcaptured. MustnotblindlymodifyCastorclaimDLNAfixed. NeedclassifylivevsVODbeforechoosingDLNAscope.

## Screenshot evidence and latest feedback
User confirms movies alsofail. UploadedScreenshot_20261124_165257_com_rabie_tv2_MainActivity.jpg showslocalVODandtoast: رفض SetAVTransportURI (رمز 0). This isNOTproofdevicefaultcode0:dlnaLastErrdefaults0andonlyparsesunprefixed<errorCode> onHTTP>=400. Networkexceptionsreturn-1withoutrecordingreason;HTTPerrorswithoutparsedSOAPfaultalsoshow0. Thuscannotdistinguishbadendpoint,timeout,SOAPfault/HTTPusingcurrenttoast. Devicevisibilityisdiscovery,notproofsuccessfulAVTransportconnection. Do not keep attributingonlyMACliveURLorassertDLNAconnectedbecausediscovered.
Normalized156comparison:dlnaSend/dlnaTryIP/dlnaDiscoverAndPlayidentical160;dlnaPostidenticalaparttrailingnewlineafterextensionconversion. Noevidenceyetnew160cause;don'tdenyreport. NeedboundedDLNAcontrolrequestdiagnostics HTTPstatus/exceptionclass/parsedSOAPfaultsanitized;neverlogstreamURL/credentials/fullresponse. No161build/publicationyet.
