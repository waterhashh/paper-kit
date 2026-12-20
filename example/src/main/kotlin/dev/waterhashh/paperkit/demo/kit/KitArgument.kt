package dev.waterhashh.paperkit.demo.kit

import dev.waterhashh.paperkit.command.ArgumentType
import org.bukkit.command.CommandSender

class KitArgument(private val kits: KitService) : ArgumentType<Kit> {

    override val displayName = "kit"

    override fun parse(sender: CommandSender, input: String): Kit? = kits.find(input)

    override fun suggest(sender: CommandSender, input: String): List<String> = kits.kits.keys.toList()
}
