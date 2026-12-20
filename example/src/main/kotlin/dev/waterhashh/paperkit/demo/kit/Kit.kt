package dev.waterhashh.paperkit.demo.kit

import org.bukkit.Material
import org.bukkit.inventory.ItemStack
import kotlin.time.Duration

class Kit(
    val id: String,
    val name: String,
    val icon: Material,
    val cooldown: Duration,
    private val items: List<ItemStack>,
) {
    fun contents(): List<ItemStack> = items.map { it.clone() }
}

sealed interface GiveResult {
    data object Given : GiveResult
    data class OnCooldown(val left: Duration) : GiveResult
}
