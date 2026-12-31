package com.rabie.tv2.domain.model

/** Mutable legacy schema; field names/defaults are an on-disk compatibility contract.
 * No Activity, Android, Firebase, persistence or player dependency. */
open class ChannelRecord {
    var n: String = ""
    var u: String = ""
    var g: String = ""
    var l: String = ""
    var id: String = ""
    var pid: String = ""
    var isF: String = ""
    var streamType: String = ""
    var streamId: String = ""
    var added: String = ""
    var desc: String = ""
    var rating: String = ""
    var year: String = ""
    var categoryId: String = ""
    var portalType: String = ""
    var movieId: String = ""
    var seasonId: String = ""
    var cmd: String = ""
    var order: Int = 0
    var isDeleted: Boolean = false
    var watchedAt: Long = 0
    var resumePos: Long = 0
}
