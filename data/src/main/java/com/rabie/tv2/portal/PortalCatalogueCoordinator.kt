package com.rabie.tv2.portal

import com.google.gson.JsonObject;
import com.rabie.tv2.domain.account.*
/** Coordinates all catalogue requests belonging to one accepted session owner.
 * One credential recovery invalidates old page callbacks and replays whole assemblies;
 * never merges pages across token revisions. Cache-commit failures do not renew credentials.
 * No Android ownership or UI callbacks are retained after termination/cancelAll. */
class PortalCatalogueCoordinator(
    private val http: PortalHttp,
    private val sessions: PortalSessionStore,
    private val cache: CatalogueSnapshotStore,
    private val now: () -> Long,
    private val recover: (SessionContext, (SessionContext?) -> Unit) -> Unit,
    private val validateRecord: (CatalogueRoute, JsonObject) -> Boolean = { _, _ -> true }
) {
    private class Job(val key: SessionKey, val route: CatalogueRoute, val ttl: Long,
                      val ready: (CatalogueSnapshot) -> Unit, val failed: (String) -> Unit) {
        var run = 0L
        var retries = 0
    }
    private val jobs = LinkedHashSet<Job>()
    private var recovering = false
    private var recoveryVersion = 0L

    fun browse(route: CatalogueRoute, ttl: Long, refresh: Boolean = false,
               ready: (CatalogueSnapshot) -> Unit, failed: (String) -> Unit) {
        val context = sessions.current() ?: return failed("No active portal session")
        val job = Job(context.lease.key, route, ttl, ready, failed)
        val start = synchronized(this) { jobs.add(job); !recovering }
        if (start) launch(job, refresh)
    }

    /** Invalid owners are cancelled silently; their UI is no longer the caller's property. */
    @Synchronized fun cancelAll() {
        jobs.clear(); recovering = false; recoveryVersion++
    }

    /** Used only for an externally accepted revision, not within the recovery callback. */
    fun sessionChanged() {
        val restart = synchronized(this) {
            recovering = false; recoveryVersion++
            jobs.forEach { it.run++ }
            jobs.toList()
        }
        restart.forEach { launch(it, true) }
    }

    /** A shared media renewal also invalidates pending catalogue page revisions.
     * If this coordinator requested the renewal, its own completion performs the replay. */
    fun sessionRevisionAccepted() {
        val restart = synchronized(this) {
            if (recovering) return
            recoveryVersion++
            jobs.forEach { it.run++ }
            jobs.toList()
        }
        restart.forEach { launch(it, true) }
    }

    private fun launch(job: Job, refresh: Boolean) {
        val context: SessionContext
        val version: Long
        synchronized(this) {
            if (job !in jobs || recovering) return
            val active = sessions.current()
            if (active == null || active.lease.key != job.key) {
                jobs.remove(job)
                return
            }
            context = active; version = ++job.run
        }
        PortalCatalogueClient(http, sessions, cache, now, validateRecord).browse(job.route, job.ttl, refresh,
            ready = { snapshot ->
                val deliver = synchronized(this) {
                    job in jobs && job.run == version && sessions.current()?.lease == context.lease && jobs.remove(job)
                }
                if (deliver) job.ready(snapshot)
            }, failure = { error -> failure(job, version, context, error) })
    }

    private fun failure(job: Job, version: Long, context: SessionContext, error: String) {
        var terminal = false
        var renew = false
        var recovery = 0L
        synchronized(this) {
            if (job !in jobs || job.run != version || sessions.current()?.lease != context.lease) return
            if (job.retries >= 1 || error == "Catalogue cache commit failed" || error == "Invalid catalogue route") {
                jobs.remove(job); terminal = true
            } else if (!recovering) {
                recovering = true; recovery = ++recoveryVersion; renew = true
                // Every old request is superseded, even if its HTTP response arrives later.
                jobs.forEach { it.run++; it.retries++ }
            }
        }
        if (terminal) { job.failed(error); return }
        if (!renew) return
        var completed = false
        val callback: (SessionContext?) -> Unit = completion@{ next ->
            val pending: List<Job>
            val accepted: Boolean
            synchronized(this) {
                if (completed || !recovering || recoveryVersion != recovery) return@completion
                completed = true
                accepted = next != null && next.lease.key == context.lease.key && sessions.current()?.lease == next.lease
                recovering = false
                pending = jobs.toList()
                if (!accepted) jobs.clear()
            }
            if (accepted) pending.forEach { launch(it, true) }
            else pending.forEach { it.failed("Catalogue session recovery failed") }
        }
        try { recover(context, callback) } catch (_: Exception) { callback(null) }
    }
}
