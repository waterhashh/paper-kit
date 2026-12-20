package dev.waterhashh.paperkit.command

import dev.waterhashh.paperkit.util.mini
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver

/**
 * Thrown from a command handler to stop execution and show a message to the sender.
 * Not an error, so no stack trace is filled.
 */
class CommandFailure(val reason: Component) : RuntimeException(null, null, false, false)

fun fail(message: String, vararg resolvers: TagResolver): Nothing =
    throw CommandFailure(message.mini(*resolvers))
