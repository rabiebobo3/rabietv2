package com.rabie.tv2.features.sources.servers

/** Mutable row model consumed by App's Android server-manager adapter. */
class ServerItem(
    name: String,
    type: String,
    host: String,
    mac: String,
    appType: String,
) {
    var name: String = name
    var type: String = type
    var host: String = host
    var mac: String = mac
    var appType: String = appType
}
