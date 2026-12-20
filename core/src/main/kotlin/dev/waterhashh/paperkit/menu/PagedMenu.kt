package dev.waterhashh.paperkit.menu

import net.kyori.adventure.text.Component
import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack

/**
 * Menu that splits a list over pages. Items go into [contentSlots],
 * arrows are placed in the bottom row only when there is more than one page.
 */
class PagedMenu<T>(
    title: Component,
    rows: Int,
    private val contentSlots: List<Int>,
    private val icon: (T) -> ItemStack,
    private val onClick: ClickContext.(T) -> Unit,
) : Menu(title, rows) {

    init {
        require(rows >= 2) { "paged menu needs at least 2 rows" }
        require(contentSlots.isNotEmpty() && contentSlots.all { it in 0 until size - 9 }) {
            "content slots must be above the bottom row"
        }
    }

    var items: List<T> = emptyList()
        set(value) {
            field = value
            page = page.coerceAtMost(pages - 1)
            render()
        }

    var page = 0
        private set

    val pages: Int
        get() = maxOf(1, (items.size + contentSlots.size - 1) / contentSlots.size)

    var previousIcon: ItemStack = item(Material.ARROW) { name("<yellow>Previous page") }
    var nextIcon: ItemStack = item(Material.ARROW) { name("<yellow>Next page") }

    /** Shown on arrow slots when there is nowhere to go, e.g. the border pane. */
    var navFiller: ItemStack? = null

    fun show(page: Int) {
        this.page = page.coerceIn(0, pages - 1)
        render()
    }

    override fun open(player: Player) {
        render()
        super.open(player)
    }

    fun render() {
        val start = page * contentSlots.size
        contentSlots.forEachIndexed { index, slot ->
            val entry = items.getOrNull(start + index)
            if (entry == null) clear(slot) else set(slot, icon(entry)) { onClick(this, entry) }
        }

        val previousSlot = size - 6
        val nextSlot = size - 4
        if (page > 0) set(previousSlot, previousIcon) { show(page - 1) } else idle(previousSlot)
        if (page < pages - 1) set(nextSlot, nextIcon) { show(page + 1) } else idle(nextSlot)
    }

    private fun idle(slot: Int) {
        val filler = navFiller
        if (filler != null) set(slot, filler) else clear(slot)
    }
}
