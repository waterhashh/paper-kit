package dev.waterhashh.paperkit.menu

import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.inventory.InventoryClickEvent
import org.bukkit.event.inventory.InventoryCloseEvent
import org.bukkit.event.inventory.InventoryDragEvent
import org.bukkit.inventory.Inventory
import org.bukkit.plugin.Plugin

internal class MenuListener : Listener {

    @EventHandler(priority = EventPriority.HIGH)
    fun onClick(event: InventoryClickEvent) {
        val menu = event.view.topInventory.menu() ?: return
        // cancel everything, including shift clicks from the player inventory
        event.isCancelled = true

        if (event.clickedInventory != event.view.topInventory) return
        val player = event.whoClicked as? Player ?: return
        menu.click(ClickContext(player, event.click, event.slot, menu))
    }

    @EventHandler(priority = EventPriority.HIGH)
    fun onDrag(event: InventoryDragEvent) {
        if (event.view.topInventory.menu() != null) event.isCancelled = true
    }

    @EventHandler
    fun onClose(event: InventoryCloseEvent) {
        val menu = event.inventory.menu() ?: return
        val player = event.player as? Player ?: return
        menu.onClose?.invoke(player)
    }

    companion object {

        fun register(plugin: Plugin) {
            plugin.server.pluginManager.registerEvents(MenuListener(), plugin)
        }

        /** Closes open menus so nobody keeps a menu whose actions point to a disabled plugin. */
        fun closeAll(plugin: Plugin) {
            plugin.server.onlinePlayers
                .filter { it.openInventory.topInventory.menu() != null }
                .forEach { it.closeInventory() }
        }

        // getHolder(false) skips the block state snapshot Paper makes by default
        private fun Inventory.menu(): Menu? = getHolder(false) as? Menu
    }
}
