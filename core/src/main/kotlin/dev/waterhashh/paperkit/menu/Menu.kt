package dev.waterhashh.paperkit.menu

import dev.waterhashh.paperkit.util.mini
import net.kyori.adventure.text.Component
import org.bukkit.Bukkit
import org.bukkit.entity.Player
import org.bukkit.event.inventory.ClickType
import org.bukkit.inventory.Inventory
import org.bukkit.inventory.InventoryHolder
import org.bukkit.inventory.ItemStack

class ClickContext(
    val player: Player,
    val click: ClickType,
    val slot: Int,
    val menu: Menu,
)

/**
 * Chest menu where every slot can have its own click action.
 * All clicks are cancelled by [MenuListener], items can't be taken out.
 */
open class Menu(title: Component, rows: Int) : InventoryHolder {

    constructor(title: String, rows: Int) : this(title.mini(), rows)

    init {
        require(rows in 1..6) { "rows must be in 1..6, got $rows" }
    }

    private val handle: Inventory = Bukkit.createInventory(this, rows * 9, title)
    private val actions = HashMap<Int, ClickContext.() -> Unit>()

    var onClose: ((Player) -> Unit)? = null

    val size: Int get() = handle.size

    override fun getInventory(): Inventory = handle

    fun set(slot: Int, item: ItemStack, action: (ClickContext.() -> Unit)? = null) {
        handle.setItem(slot, item)
        if (action != null) actions[slot] = action else actions.remove(slot)
    }

    fun clear(slot: Int) {
        handle.setItem(slot, null)
        actions.remove(slot)
    }

    fun fill(item: ItemStack, slots: Iterable<Int> = 0 until size) {
        slots.forEach { if (handle.getItem(it) == null) set(it, item) }
    }

    /** Puts [item] on every slot of the outer frame that is still empty. */
    fun border(item: ItemStack) {
        val rows = size / 9
        fill(item, (0 until size).filter { it < 9 || it >= size - 9 || it % 9 == 0 || it % 9 == 8 || rows <= 2 })
    }

    open fun open(player: Player) {
        player.openInventory(handle)
    }

    internal fun click(context: ClickContext) {
        actions[context.slot]?.invoke(context)
    }
}

inline fun menu(title: String, rows: Int, block: Menu.() -> Unit): Menu = Menu(title, rows).apply(block)
