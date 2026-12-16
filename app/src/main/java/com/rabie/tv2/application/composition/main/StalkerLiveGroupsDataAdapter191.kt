package com.rabie.tv2.application.composition.main

import android.net.Uri
import android.os.Handler
import android.os.Looper
import com.rabie.tv2.data.sources.StalkerLiveGroupCache191
import com.rabie.tv2.data.sources.StalkerLiveGroupRepository
import com.rabie.tv2.data.sources.StalkerRenewOnceTransport
import com.rabie.tv2.domain.model.ChannelRecord
import com.rabie.tv2.domain.sources.ScopedTextTransport191
import com.rabie.tv2.domain.sources.TextRequestTransport
import com.rabie.tv2.features.sources.binding.StalkerLiveGroupsDataPort191
import java.io.File
import java.util.concurrent.Executors

internal class StalkerLiveGroupsDataAdapter191(cacheDir: File) : StalkerLiveGroupsDataPort191 {
    private val cache = StalkerLiveGroupCache191(File(cacheDir, "stalker-live-groups-v1"), { StalkerGroupKey191.get() })
    private val main = Handler(Looper.getMainLooper())
    companion object { private val disk = Executors.newSingleThreadExecutor() }

    override fun load(api: String, genre: String, name: String, cacheIdentity: String, transport: TextRequestTransport,
                      valid: () -> Boolean, renew: ((Boolean) -> Unit) -> Unit,
                      allow: (ChannelRecord) -> Boolean, page: (List<ChannelRecord>) -> Unit,
                      complete: (Boolean) -> Unit, failure: () -> Unit) {
        val scope = listOf(cacheIdentity, genre, name).joinToString("") { "${it.length}:$it" }
        disk.execute {
            val cached = cache.read(scope, genre, name)
            main.post {
                if (!valid()) return@post
                if (cached != null) {
                    page(cached.filter(allow))
                    if (valid()) complete(true)
                } else {
                    val retry = StalkerRenewOnceTransport(transport, valid, renew)
                    val scoped = ScopedTextTransport191(retry, valid)
                    val received = ArrayList<ChannelRecord>()
                    StalkerLiveGroupRepository(scoped, { Uri.encode(it) }, { ChannelRecord() }, valid)
                        .loadProgressively(api, genre, name, allow, { entries ->
                            if (valid()) { received.addAll(entries); page(entries) }
                        }, { verified ->
                            if (valid()) {
                                if (verified) {
                                    val snapshot = ArrayList(received)
                                    // No UI state is read on the disk worker; only validated complete snapshots reach it.
                                    disk.execute { cache.writeComplete(scope, snapshot) }
                                }
                                complete(verified)
                            }
                        }) { if (valid()) failure() }
                }
            }
        }
    }
}
