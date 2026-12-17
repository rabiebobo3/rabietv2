package com.rabie.tv2.features.sources.binding

/**
 * Aggregate compatibility contract retained only for the legacy screen composition.
 * Workflow contracts remain independent; transport is composed explicitly here rather
 * than being inherited by catalogue, session, and series responsibilities.
 */
internal interface StalkerDataPort191 :
    StalkerTransportPort191,
    StalkerSessionDataPort191,
    StalkerCatalogueDataPort191,
    StalkerSeriesDataPort191
