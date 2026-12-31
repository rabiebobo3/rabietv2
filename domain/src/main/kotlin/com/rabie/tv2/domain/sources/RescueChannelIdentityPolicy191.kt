package com.rabie.tv2.domain.sources

import com.rabie.tv2.domain.compat.RescueNames136

/** Identity fields from one legacy backup-links channel row. */
data class BackupChannelIdentity191(
    val key: String,
    val name: String?,
    val alternativeNames: String?
)

/** Identity fields from one panel rescue channel row. */
data class PanelRescueChannelIdentity191(
    val key: String,
    val name: String?,
    val aliases: String?
)

/** Pure matching policy for the two persisted rescue channel shapes. */
object RescueChannelIdentityPolicy191 {
    /** The target is already normalized by the existing failover session adapter. */
    fun matchesBackupChannel(channel: BackupChannelIdentity191, normalizedTarget: String): Boolean {
        val candidates = buildList {
            add(channel.key)
            channel.name?.let(::add)
            channel.alternativeNames?.split("|", ",", "،")?.let(::addAll)
        }.map(RescueNames136::normalize).filter(String::isNotBlank)
        return RescueChannelMatcher191.matches(candidates, normalizedTarget)
    }

    /** The target is already normalized by the existing failover session adapter. */
    fun matchesPanelRescueChannel(channel: PanelRescueChannelIdentity191, normalizedTarget: String): Boolean {
        val candidates = buildList {
            add(channel.key)
            channel.name?.let(::add)
            channel.aliases?.let { addAll(RescueNames136.aliases(it)) }
        }.map(RescueNames136::normalize).filter(String::isNotBlank)
        return RescueChannelMatcher191.matches(candidates, normalizedTarget)
    }
}
