package dev.waterhashh.paperkit.demo.kit

import dev.waterhashh.paperkit.config.ConfigFile
import dev.waterhashh.paperkit.demo.DemoConfig
import dev.waterhashh.paperkit.demo.KitEntry
import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import java.util.logging.Logger
import kotlin.time.Duration.Companion.seconds

class KitService(
    private val config: ConfigFile<DemoConfig>,
    private val cooldowns: CooldownService,
    private val logger: Logger,
) {

    var kits: Map<String, Kit> = emptyMap()
        private set

    init {
        rebuild()
    }

    fun find(id: String): Kit? = kits[id.lowercase()]

    /** Returns false if config.yml is broken, old kits stay active in that case. */
    fun reload(): Boolean {
        if (!config.load()) return false
        rebuild()
        return true
    }

    fun remaining(player: Player, kit: Kit) = cooldowns.remaining(player.uniqueId, kit.id)

    fun give(player: Player, kit: Kit, ignoreCooldown: Boolean = false): GiveResult {
        if (!ignoreCooldown) {
            val left = remaining(player, kit)
            if (left.isPositive()) return GiveResult.OnCooldown(left)
        }

        val leftovers = player.inventory.addItem(*kit.contents().toTypedArray())
        leftovers.values.forEach { player.world.dropItemNaturally(player.location, it) }

        if (!ignoreCooldown) cooldowns.start(player.uniqueId, kit.id, kit.cooldown)
        return GiveResult.Given
    }

    private fun rebuild() {
        kits = config.value.kits
            .mapNotNull { it.toKit() }
            .associateBy { it.id }
    }

    private fun KitEntry.toKit(): Kit? {
        val iconType = material(icon) ?: run {
            logger.warning("Kit '$id': unknown icon '$icon', skipped")
            return null
        }
        val stacks = items.mapNotNull { entry ->
            val type = material(entry.material)
            if (type == null) logger.warning("Kit '$id': unknown item '${entry.material}', skipped")
            type?.let { ItemStack(it, entry.amount.coerceIn(1, it.maxStackSize)) }
        }
        return Kit(id.lowercase(), name, iconType, cooldownSeconds.seconds, stacks)
    }

    private fun material(name: String): Material? =
        Material.matchMaterial(name)?.takeIf { it.isItem && !it.isAir }
}
