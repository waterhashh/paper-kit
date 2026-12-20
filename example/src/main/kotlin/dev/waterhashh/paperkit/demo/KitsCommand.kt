package dev.waterhashh.paperkit.demo

import dev.waterhashh.paperkit.command.Command
import dev.waterhashh.paperkit.command.Default
import dev.waterhashh.paperkit.command.Subcommand
import dev.waterhashh.paperkit.config.ConfigFile
import dev.waterhashh.paperkit.demo.kit.Kit
import dev.waterhashh.paperkit.demo.kit.KitMenu
import dev.waterhashh.paperkit.demo.kit.KitService
import dev.waterhashh.paperkit.util.send
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player

@Command("kits", aliases = ["kit"], description = "Наборы предметов")
class KitsCommand(
    private val kits: KitService,
    private val config: ConfigFile<DemoConfig>,
) {

    private val messages get() = config.value.messages

    @Default
    fun open(player: Player) {
        KitMenu(player, kits, messages).open()
    }

    @Subcommand("give", permission = "paperkit.demo.give")
    fun give(sender: CommandSender, target: Player, kit: Kit) {
        kits.give(target, kit, ignoreCooldown = true)
        sender.send(
            messages.given,
            Placeholder.parsed("kit", kit.name),
            Placeholder.unparsed("player", target.name),
        )
    }

    @Subcommand("reload", permission = "paperkit.demo.reload")
    fun reload(sender: CommandSender) {
        if (!kits.reload()) {
            sender.send(messages.reloadFailed)
            return
        }
        sender.send(messages.reloaded, Placeholder.unparsed("count", kits.kits.size.toString()))
    }
}
