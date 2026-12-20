package dev.waterhashh.paperkit.command

import org.bukkit.Bukkit
import org.bukkit.Material
import org.bukkit.World
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player

interface ArgumentType<T : Any> {

    /** Name shown in error messages when the input can't be parsed. */
    val displayName: String

    /** Null means the input is invalid. */
    fun parse(sender: CommandSender, input: String): T?

    fun suggest(sender: CommandSender, input: String): List<String> = emptyList()
}

class ArgumentTypes {

    private val types = HashMap<Class<*>, ArgumentType<*>>()

    init {
        register(String::class.java, simple("text") { it })
        registerBoth(Int::class.javaPrimitiveType!!, Int::class.javaObjectType, simple("number") { it.toIntOrNull() })
        registerBoth(Long::class.javaPrimitiveType!!, Long::class.javaObjectType, simple("number") { it.toLongOrNull() })
        registerBoth(Double::class.javaPrimitiveType!!, Double::class.javaObjectType, simple("number") { it.toDoubleOrNull() })
        registerBoth(Boolean::class.javaPrimitiveType!!, Boolean::class.javaObjectType, BooleanArgument)
        register(Player::class.java, PlayerArgument)
        register(World::class.java, WorldArgument)
        register(Material::class.java, MaterialArgument)
    }

    fun <T : Any> register(type: Class<T>, argument: ArgumentType<T>) {
        types[type] = argument
    }

    inline fun <reified T : Any> register(argument: ArgumentType<T>) = register(T::class.java, argument)

    fun find(type: Class<*>): ArgumentType<*>? = types[type]

    private fun registerBoth(primitive: Class<*>, boxed: Class<*>, argument: ArgumentType<*>) {
        types[primitive] = argument
        types[boxed] = argument
    }

    private fun <T : Any> simple(name: String, parser: (String) -> T?) = object : ArgumentType<T> {
        override val displayName = name
        override fun parse(sender: CommandSender, input: String) = parser(input)
    }
}

private object BooleanArgument : ArgumentType<Boolean> {
    override val displayName = "true/false"

    override fun parse(sender: CommandSender, input: String) = when (input.lowercase()) {
        "true", "yes", "on" -> true
        "false", "no", "off" -> false
        else -> null
    }

    override fun suggest(sender: CommandSender, input: String) = listOf("true", "false")
}

private object PlayerArgument : ArgumentType<Player> {
    override val displayName = "player"

    override fun parse(sender: CommandSender, input: String): Player? = Bukkit.getPlayerExact(input)

    override fun suggest(sender: CommandSender, input: String): List<String> {
        val viewer = sender as? Player
        return Bukkit.getOnlinePlayers()
            .filter { viewer == null || viewer.canSee(it) }
            .map { it.name }
    }
}

private object WorldArgument : ArgumentType<World> {
    override val displayName = "world"

    override fun parse(sender: CommandSender, input: String): World? = Bukkit.getWorld(input)

    override fun suggest(sender: CommandSender, input: String) = Bukkit.getWorlds().map { it.name }
}

private object MaterialArgument : ArgumentType<Material> {
    override val displayName = "material"

    private val names by lazy {
        Material.entries.filter { !it.isLegacy }.map { it.name.lowercase() }
    }

    override fun parse(sender: CommandSender, input: String): Material? =
        Material.matchMaterial(input)?.takeUnless { it.isLegacy }

    override fun suggest(sender: CommandSender, input: String) = names
}
