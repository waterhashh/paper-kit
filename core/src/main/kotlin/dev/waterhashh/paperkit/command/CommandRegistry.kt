package dev.waterhashh.paperkit.command

import org.bukkit.plugin.Plugin

/**
 * Turns annotated objects into server commands.
 *
 * ```
 * @Command("heal", permission = "demo.heal")
 * class HealCommand {
 *     @Default
 *     fun heal(player: Player, @Optional target: Player?) { ... }
 * }
 * ```
 */
class CommandRegistry(private val plugin: Plugin) {

    val arguments = ArgumentTypes()
    val messages = CommandMessages()

    private val registered = mutableListOf<KitCommand>()

    fun register(vararg handlers: Any) {
        handlers.forEach(::registerOne)
    }

    fun unregisterAll() {
        if (registered.isEmpty()) return
        val map = plugin.server.commandMap
        map.knownCommands.values.removeIf { known -> registered.any { it === known } }
        registered.forEach { it.unregister(map) }
        registered.clear()
        plugin.server.onlinePlayers.forEach { it.updateCommands() }
    }

    private fun registerOne(instance: Any) {
        val type = instance.javaClass
        val info = type.getAnnotation(Command::class.java)
            ?: throw IllegalArgumentException("${type.simpleName} is not annotated with @Command")

        var default: Handler? = null
        val subcommands = LinkedHashMap<String, Handler>()

        for (method in type.declaredMethods) {
            method.getAnnotation(Default::class.java)?.let {
                check(default == null) { "${type.simpleName} has more than one @Default handler" }
                default = Handler.create(instance, method, null, it.permission.ifEmpty { null }, arguments)
            }

            method.getAnnotation(Subcommand::class.java)?.let { sub ->
                val name = sub.name.lowercase()
                val handler = Handler.create(instance, method, name, sub.permission.ifEmpty { null }, arguments)
                (listOf(name) + sub.aliases.map { it.lowercase() }).forEach { key ->
                    check(subcommands.putIfAbsent(key, handler) == null) {
                        "${type.simpleName}: subcommand '$key' is declared twice"
                    }
                }
            }
        }

        check(default != null || subcommands.isNotEmpty()) {
            "${type.simpleName} has no @Default or @Subcommand methods"
        }

        val command = KitCommand(
            plugin = plugin,
            messages = messages,
            name = info.name,
            description = info.description,
            aliases = info.aliases.toList(),
            permission = info.permission.ifEmpty { null },
            default = default,
            subcommands = subcommands,
        )
        plugin.server.commandMap.register(plugin.name.lowercase(), command)
        registered += command
    }
}
