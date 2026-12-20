package dev.waterhashh.paperkit.menu

import dev.waterhashh.paperkit.util.mini
import dev.waterhashh.paperkit.util.noItalic
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver
import org.bukkit.Material
import org.bukkit.inventory.ItemFlag
import org.bukkit.inventory.ItemStack

class ItemBuilder(material: Material, amount: Int = 1) {

    private val stack = ItemStack(material, amount)
    private var name: Component? = null
    private val lore = mutableListOf<Component>()
    private var glow = false
    private val flags = mutableSetOf<ItemFlag>()

    fun name(text: String, vararg resolvers: TagResolver) {
        name = text.mini(*resolvers).noItalic()
    }

    fun lore(vararg lines: String) {
        lines.mapTo(lore) { it.mini().noItalic() }
    }

    fun loreLine(line: String, vararg resolvers: TagResolver) {
        lore += line.mini(*resolvers).noItalic()
    }

    fun glow() {
        glow = true
    }

    fun hide(vararg flags: ItemFlag) {
        this.flags.addAll(flags)
    }

    fun build(): ItemStack {
        stack.editMeta { meta ->
            name?.let { meta.displayName(it) }
            if (lore.isNotEmpty()) meta.lore(lore)
            if (glow) meta.setEnchantmentGlintOverride(true)
            if (flags.isNotEmpty()) meta.addItemFlags(*flags.toTypedArray())
        }
        return stack
    }
}

inline fun item(material: Material, amount: Int = 1, block: ItemBuilder.() -> Unit = {}): ItemStack =
    ItemBuilder(material, amount).apply(block).build()
