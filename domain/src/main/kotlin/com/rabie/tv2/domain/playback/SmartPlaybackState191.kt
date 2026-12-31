package com.rabie.tv2.domain.playback

/** One screen-owned smart playback state, shared by all playback policies. */
class SmartPlaybackState191 {
    var smartDynBuffer: Boolean = true
    var smartRadar: Boolean = true
    var smartBandwidthBps: Long = 0
    var smartLowStreak: Int = 0
    var quick429: Int = 0
    var fmtSwapped9: Boolean = false
    var refillN9: Int = 0
    var refillLast9: Long = 0
    var smartQLevel: Int = 0
    var userQ: Int = -1
    var smartGoodTicks: Int = 0
    var dataSaver: Boolean = false
    var smartPosMs: Long = 0
    var smartStallTicks: Int = 0
    var smartStallReloads: Int = 0
    var smartRadarLastSwitch: Long = 0
    var smartMirrorIdx: Int = -1
    var hbTicks: Int = 0
    var watchdogArmed: Boolean = false
    var watchdogT: Long = 0
    var m3uRetries: Int = 0
    var netSeenOnce: Boolean = false
    var errRetryCount: Int = 0
}
