package dev.waterhashh.paperkit.command

import org.bukkit.command.CommandSender
import org.bukkit.entity.Player
import java.lang.reflect.Method

internal class Parameter(
    val name: String,
    val type: ArgumentType<*>,
    val optional: Boolean,
    val greedy: Boolean,
) {
    val usage: String
        get() = if (optional) "[$name]" else "<$name>"
}

/** One invokable method: a subcommand or the default handler of a command. */
internal class Handler(
    private val instance: Any,
    private val method: Method,
    /** Subcommand name without aliases, null for the default handler. */
    val primaryName: String?,
    val permission: String?,
    val parameters: List<Parameter>,
    private val senderType: Class<*>,
) {

    val playerOnly: Boolean = Player::class.java.isAssignableFrom(senderType)

    fun canUse(sender: CommandSender): Boolean = permission == null || sender.hasPermission(permission)

    fun accepts(sender: CommandSender): Boolean = senderType.isInstance(sender)

    fun usage(prefix: String): String =
        (listOf(prefix) + parameters.map { it.usage }).joinToString(" ")

    fun invoke(sender: CommandSender, values: List<Any?>) {
        method.invoke(instance, sender, *values.toTypedArray())
    }

    companion object {

        fun create(
            instance: Any,
            method: Method,
            primaryName: String?,
            permission: String?,
            types: ArgumentTypes,
        ): Handler {
            val where = "${instance.javaClass.simpleName}.${method.name}"
            val params = method.parameters
            require(params.isNotEmpty() && CommandSender::class.java.isAssignableFrom(params[0].type)) {
                "$where: first parameter must be CommandSender or Player"
            }

            val parsed = params.drop(1).mapIndexed { index, param ->
                val type = types.find(param.type)
                    ?: error("$where: no argument type registered for ${param.type.simpleName}")
                val optional = param.isAnnotationPresent(Optional::class.java)
                val greedy = param.isAnnotationPresent(Greedy::class.java)

                require(!(optional && param.type.isPrimitive)) {
                    "$where: optional parameter '${param.name}' must be nullable"
                }
                require(!greedy || (param.type == String::class.java && index == params.size - 2)) {
                    "$where: only the last String parameter can be greedy"
                }

                Parameter(
                    name = param.getAnnotation(Name::class.java)?.value ?: param.name,
                    type = type,
                    optional = optional,
                    greedy = greedy,
                )
            }

            val firstOptional = parsed.indexOfFirst { it.optional }
            require(firstOptional == -1 || parsed.drop(firstOptional).all { it.optional }) {
                "$where: required parameters can't follow optional ones"
            }

            method.isAccessible = true
            return Handler(instance, method, primaryName, permission, parsed, params[0].type)
        }
    }
}
