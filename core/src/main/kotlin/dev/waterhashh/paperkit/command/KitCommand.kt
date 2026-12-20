package dev.waterhashh.paperkit.command

import dev.waterhashh.paperkit.util.send
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder
import org.bukkit.command.CommandSender
import org.bukkit.plugin.Plugin
import java.lang.reflect.InvocationTargetException
import java.util.logging.Level

internal class KitCommand(
    private val plugin: Plugin,
    private val messages: CommandMessages,
    name: String,
    description: String,
    aliases: List<String>,
    permission: String?,
    private val default: Handler?,
    private val subcommands: Map<String, Handler>,
) : org.bukkit.command.Command(name, description, "/$name", aliases) {

    init {
        this.permission = permission
    }

    override fun execute(sender: CommandSender, commandLabel: String, args: Array<out String>): Boolean {
        if (!testPermissionSilent(sender)) {
            sender.send(messages.noPermission)
            return true
        }

        val sub = args.firstOrNull()?.let { subcommands[it.lowercase()] }
        when {
            sub != null -> dispatch(sender, sub, "/$commandLabel ${args[0].lowercase()}", args.drop(1))
            default != null -> dispatch(sender, default, "/$commandLabel", args.toList())
            else -> sender.send(
                messages.unknownSubcommand,
                Placeholder.unparsed("list", visibleSubcommands(sender).joinToString(", ")),
            )
        }
        return true
    }

    override fun tabComplete(sender: CommandSender, alias: String, args: Array<out String>): List<String> {
        if (!testPermissionSilent(sender) || args.isEmpty()) return emptyList()

        val current = args.last()
        val sub = if (args.size > 1) subcommands[args[0].lowercase()] else null

        val options = when {
            sub != null -> suggestFor(sender, sub, args.size - 2, current)
            args.size == 1 -> visibleSubcommands(sender) + (default?.let { suggestFor(sender, it, 0, current) } ?: emptyList())
            else -> default?.let { suggestFor(sender, it, args.size - 1, current) } ?: emptyList()
        }
        return options.filter { it.startsWith(current, ignoreCase = true) }.distinct()
    }

    private fun dispatch(sender: CommandSender, handler: Handler, label: String, args: List<String>) {
        if (!handler.canUse(sender)) {
            sender.send(messages.noPermission)
            return
        }
        if (!handler.accepts(sender)) {
            sender.send(if (handler.playerOnly) messages.playersOnly else messages.noPermission)
            return
        }

        try {
            handler.invoke(sender, parse(sender, handler, label, args))
        } catch (e: CommandFailure) {
            sender.sendMessage(e.reason)
        } catch (e: InvocationTargetException) {
            when (val cause = e.targetException) {
                is CommandFailure -> sender.sendMessage(cause.reason)
                else -> {
                    plugin.logger.log(Level.SEVERE, "Error while running $label", cause)
                    sender.send(messages.internalError)
                }
            }
        }
    }

    private fun parse(sender: CommandSender, handler: Handler, label: String, args: List<String>): List<Any?> {
        val usage = { fail(messages.usage, Placeholder.unparsed("usage", handler.usage(label))) }
        val values = ArrayList<Any?>(handler.parameters.size)
        var cursor = 0

        for (param in handler.parameters) {
            if (cursor >= args.size) {
                if (!param.optional) usage()
                values += null
                continue
            }

            val input = if (param.greedy) args.drop(cursor).joinToString(" ") else args[cursor]
            cursor = if (param.greedy) args.size else cursor + 1

            values += param.type.parse(sender, input) ?: fail(
                messages.invalidArgument,
                Placeholder.unparsed("input", input),
                Placeholder.unparsed("name", param.type.displayName),
            )
        }

        if (cursor < args.size) usage()
        return values
    }

    private fun suggestFor(sender: CommandSender, handler: Handler, index: Int, input: String): List<String> {
        if (!handler.canUse(sender)) return emptyList()
        val param = handler.parameters.getOrNull(index)
            ?: handler.parameters.lastOrNull()?.takeIf { it.greedy }
            ?: return emptyList()
        return param.type.suggest(sender, input)
    }

    private fun visibleSubcommands(sender: CommandSender): List<String> =
        subcommands.entries
            .filter { (name, handler) -> handler.canUse(sender) && handler.primaryName == name }
            .map { it.key }
}
