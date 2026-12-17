package com.rabie.tv2.domain.model

/** Mutable legacy schema; field names/defaults are an on-disk compatibility contract.
 * No Activity, Android, Firebase, persistence or player dependency. */
open class ServerRecord {
    var id: String = ""
    var name: String = ""
    var type: String = ""
    var url: String = ""
    var username: String = ""
    var password: String = ""
    var mac: String = ""
    var filePath: String = ""
    var isActive: String = ""
}
