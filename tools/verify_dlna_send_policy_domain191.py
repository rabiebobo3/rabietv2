from pathlib import Path
app = Path('feature/dlna/src/main/java/com/rabie/tv2/features/dlna/control/DlnaSend191.kt').read_text()
main_app = Path('app/src/main/java/com/rabie/tv2/features/dlna/live/MainDlna.kt').read_text()
service = Path('app/src/main/java/com/rabie/tv2/features/dlna/live/DlnaCastService.kt').read_text()
dom = Path('domain/src/main/kotlin/com/rabie/tv2/domain/dlna/DlnaSendPolicy191.kt').read_text()
test = Path('tests/unit/domain/kotlin/com/rabie/tv2/domain/dlna/DlnaSendPolicy191Test.kt').read_text()
checks = {
    'feature sender delegates candidate planning and SOAP envelopes to Domain': all(c in app for c in ('DlnaSendPolicy191.planCandidates(', 'DlnaSendPolicy191.stopEnvelope(', 'DlnaSendPolicy191.playEnvelopes(', 'DlnaSendPolicy191.setUriEnvelope(')),
    'App status probe and foreground STOP reuse Domain envelope policies': 'DlnaSendPolicy191.transportInfoEnvelope(stS)' in main_app and 'DlnaSendPolicy191.transportState(r2)' in main_app and 'DlnaSendPolicy191.streamMime(u)' in main_app and 'DlnaSendPolicy191.serviceStopEnvelope(svc)' in service and 'r2.indexOf("<CurrentTransportState>")' not in main_app and '<s:Envelope xmlns:s=' not in main_app and '<s:Envelope xmlns:s=' not in service,
    'domain policy is pure JVM': not any(x in dom for x in ('import android.', 'import androidx.', 'com.rabie.tv2.features', 'com.rabie.tv2.data')),
    'JUnit tests cover candidate order and SOAP/DIDL envelopes': all(t in test for t in ('m3u8CandidateOrderPreservesProxyDirectTsAndProxyTsFallbacks', 'buildsEscapedSoapEnvelopesWithAndWithoutDidl', 'serviceStopEnvelopePreservesLegacyCompactSoapBody', 'transportInfoEnvelopePreservesLegacyStatusProbeBody', 'transportStateExtractionRetainsLegacyOffsetAndTrimRules', 'streamMimePreservesLegacyCaseSubstringOrderAndFallback')),
}
for k, ok in checks.items():
    print(('PASS ' if ok else 'FAIL ') + k)
raise SystemExit(0 if all(checks.values()) else 1)
