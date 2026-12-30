package com.rabie.tv2.domain.settings

/** Framework-free values supported by the legacy preference stores. */
sealed class SettingValue191 {
    data class Text(val value: String) : SettingValue191()
    data class Flag(val value: Boolean) : SettingValue191()
    data class Whole(val value: Int) : SettingValue191()
    data class Counter(val value: Long) : SettingValue191()
    data class Decimal(val value: Float) : SettingValue191()
    data class TextSet(val value: Set<String>) : SettingValue191()
}

/** Immutable view of the supported settings in one legacy preference namespace. */
data class SettingsSnapshot191(
    val kidsModeEnabled: Boolean = false,
    val values: Map<String, SettingValue191> = emptyMap()
) {
    fun value(key: String): SettingValue191? = values[key]
    fun text(key: String, default: String = ""): String =
        (values[key] as? SettingValue191.Text)?.value ?: default
    fun flag(key: String, default: Boolean = false): Boolean =
        (values[key] as? SettingValue191.Flag)?.value ?: default
    fun whole(key: String, default: Int = 0): Int =
        (values[key] as? SettingValue191.Whole)?.value ?: default
    fun counter(key: String, default: Long = 0L): Long =
        (values[key] as? SettingValue191.Counter)?.value ?: default
    fun decimal(key: String, default: Float = 0f): Float =
        (values[key] as? SettingValue191.Decimal)?.value ?: default
    fun textSet(key: String, default: Set<String> = emptySet()): Set<String> =
        (values[key] as? SettingValue191.TextSet)?.value ?: default
}

/** Persistence port. Implementations must update only the addressed key. */
interface SettingsRepository191 {
    fun read(): SettingsSnapshot191
    fun setKidsModeEnabled(enabled: Boolean): SettingsSnapshot191
    fun write(key: String, value: SettingValue191): SettingsSnapshot191
    /** Default compatibility implementation; persistent adapters may override atomically. */
    fun writeAll(values: Map<String, SettingValue191>): SettingsSnapshot191 {
        var snapshot = read()
        values.forEach { (key, value) -> snapshot = write(key, value) }
        return snapshot
    }
    fun remove(key: String): SettingsSnapshot191
    fun observe(listener: (SettingsSnapshot191) -> Unit): AutoCloseable
}

/**
 * Owns the current snapshot and serialized mutations. Repository callbacks are converted
 * into immutable snapshots before they are published to feature observers.
 */
class SettingsFeatureSession191(private val repository: SettingsRepository191) : AutoCloseable {
    @Volatile private var current = SettingsSnapshot191()
    private val observerLock = Any()
    private val observers = LinkedHashSet<(SettingsSnapshot191) -> Unit>()
    @Volatile private var repositoryObservation: AutoCloseable? = null
    @Volatile private var closed = false

    fun snapshot(): SettingsSnapshot191 = current
    fun value(key: String): SettingValue191? = current.value(key)

    @Synchronized
    fun refresh(): SettingsSnapshot191 {
        check(!closed) { "Settings session is closed" }
        val next = repository.read()
        current = next
        return next
    }

    @Synchronized
    fun setKidsModeEnabled(enabled: Boolean): SettingsSnapshot191 {
        check(!closed) { "Settings session is closed" }
        return repository.setKidsModeEnabled(enabled).also { current = it }
    }

    @Synchronized
    fun set(key: String, value: SettingValue191): SettingsSnapshot191 {
        check(!closed) { "Settings session is closed" }
        require(key.isNotBlank()) { "Setting key must not be blank" }
        return repository.write(key, value).also { current = it }
    }

    @Synchronized
    fun setAll(values: Map<String, SettingValue191>): SettingsSnapshot191 {
        check(!closed) { "Settings session is closed" }
        require(values.keys.all { it.isNotBlank() }) { "Setting keys must not be blank" }
        return repository.writeAll(values).also { current = it }
    }

    @Synchronized
    fun remove(key: String): SettingsSnapshot191 {
        check(!closed) { "Settings session is closed" }
        require(key.isNotBlank()) { "Setting key must not be blank" }
        return repository.remove(key).also { current = it }
    }

    /** Registers one observer; the repository listener is shared until the last observer closes. */
    fun observe(emitCurrent: Boolean = true, listener: (SettingsSnapshot191) -> Unit): AutoCloseable {
        check(!closed) { "Settings session is closed" }
        synchronized(observerLock) {
            observers.add(listener)
            if (repositoryObservation == null) {
                repositoryObservation = repository.observe { next ->
                    if (!closed) {
                        current = next
                        val targets = synchronized(observerLock) { observers.toList() }
                        targets.forEach { it(next) }
                    }
                }
            }
        }
        if (emitCurrent) listener(current)
        var registrationClosed = false
        return AutoCloseable {
            synchronized(observerLock) {
                if (!registrationClosed) {
                    registrationClosed = true
                    observers.remove(listener)
                    if (observers.isEmpty()) {
                        repositoryObservation?.close()
                        repositoryObservation = null
                    }
                }
            }
        }
    }

    override fun close() {
        synchronized(observerLock) {
            if (closed) return
            closed = true
            observers.clear()
            repositoryObservation?.close()
            repositoryObservation = null
        }
    }
}
