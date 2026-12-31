package com.rabie.tv2.features.sources.binding

/** Narrow per-workflow views; transport and decoding contracts remain independently defined. */
interface StalkerSessionWorkflowPort191 : StalkerTransportPort191, StalkerSessionDataPort191
interface StalkerCatalogueWorkflowPort191 : StalkerTransportPort191, StalkerCatalogueDataPort191
interface StalkerSeriesWorkflowPort191 : StalkerTransportPort191, StalkerSeriesDataPort191

/** Compatibility adapter supplies all workflow capabilities at the composition boundary. */
interface StalkerDataPort191 :
    StalkerSessionWorkflowPort191,
    StalkerCatalogueWorkflowPort191,
    StalkerSeriesWorkflowPort191
