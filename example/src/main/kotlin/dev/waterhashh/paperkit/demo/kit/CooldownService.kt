package dev.waterhashh.paperkit.demo.kit

import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

/** In-memory cooldowns, reset on restart. Good enough for a demo, a real plugin would store them. */
class CooldownService(private val clock: () -> Long = System::currentTimeMillis) {

    private val until = ConcurrentHashMap<Key, Long>()

    fun remaining(player: UUID, id: String): Duration {
        val end = until[Key(player, id)] ?: return Duration.ZERO
        val left = end - clock()
        return if (left > 0) left.milliseconds else Duration.ZERO
    }

    fun start(player: UUID, id: String, duration: Duration) {
        if (duration.isPositive()) until[Key(player, id)] = clock() + duration.inWholeMilliseconds
    }

    fun clear(player: UUID) {
        until.keys.removeIf { it.player == player }
    }

    private data class Key(val player: UUID, val id: String)
}
