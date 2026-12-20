package dev.waterhashh.paperkit.demo.kit

import dev.waterhashh.paperkit.demo.Messages
import dev.waterhashh.paperkit.menu.PagedMenu
import dev.waterhashh.paperkit.menu.item
import dev.waterhashh.paperkit.util.format
import dev.waterhashh.paperkit.util.mini
import dev.waterhashh.paperkit.util.send
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder
import org.bukkit.Material
import org.bukkit.Sound
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemFlag

class KitMenu(
    private val viewer: Player,
    private val kits: KitService,
    private val messages: Messages,
) {

    private val menu = PagedMenu<Kit>(
        title = messages.menuTitle.mini(),
        rows = 4,
        contentSlots = (10..16) + (19..25),
        icon = ::icon,
        onClick = { kit -> claim(kit) },
    )

    init {
        val pane = item(Material.GRAY_STAINED_GLASS_PANE) { name(" ") }
        menu.navFiller = pane
        menu.border(pane)
        menu.items = kits.kits.values.toList()
    }

    fun open() = menu.open(viewer)

    private fun icon(kit: Kit) = item(kit.icon) {
        name(kit.name)
        hide(ItemFlag.HIDE_ATTRIBUTES)

        val left = kits.remaining(viewer, kit)
        if (left.isPositive()) {
            loreLine(messages.iconCooldown, Placeholder.unparsed("time", left.format("ч", "м", "с")))
        } else {
            loreLine(messages.iconReady)
            glow()
        }
    }

    private fun claim(kit: Kit) {
        val kitName = Placeholder.parsed("kit", kit.name)
        when (val result = kits.give(viewer, kit)) {
            GiveResult.Given -> {
                viewer.send(messages.received, kitName)
                viewer.playSound(viewer.location, Sound.ENTITY_ITEM_PICKUP, 1f, 1f)
            }
            is GiveResult.OnCooldown -> {
                viewer.send(messages.cooldown, kitName, Placeholder.unparsed("time", result.left.format("ч", "м", "с")))
                viewer.playSound(viewer.location, Sound.BLOCK_NOTE_BLOCK_BASS, 1f, 0.6f)
            }
        }
        menu.render()
    }
}
