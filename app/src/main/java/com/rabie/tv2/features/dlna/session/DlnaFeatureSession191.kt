package com.rabie.tv2.features.dlna.session

import com.rabie.tv2.features.dlna.control.DlnaControlTransport191
import com.rabie.tv2.features.dlna.discovery.DlnaDiscovery191

/** Owns the screen's DLNA SOAP command transport and SSDP discovery lifetime. */
internal class DlnaFeatureSession191(
    diagnostics: (Exception) -> Unit
) {
    val control = DlnaControlTransport191 { error -> diagnostics(error) }
    val discovery = DlnaDiscovery191(diagnostics = diagnostics)

    fun close() {
        control.cancelCommand()
        discovery.close()
    }
}
