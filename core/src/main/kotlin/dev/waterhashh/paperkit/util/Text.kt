package dev.waterhashh.paperkit.util

import net.kyori.adventure.audience.Audience
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.TextDecoration
import net.kyori.adventure.text.minimessage.MiniMessage
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver

private val miniMessage = MiniMessage.miniMessage()

fun String.mini(vararg resolvers: TagResolver): Component =
    miniMessage.deserialize(this, *resolvers)

/** Items render names in italic by default, this turns it off unless the text sets it. */
fun Component.noItalic(): Component =
    decorationIfAbsent(TextDecoration.ITALIC, TextDecoration.State.FALSE)

fun Audience.send(message: String, vararg resolvers: TagResolver) {
    if (message.isNotEmpty()) sendMessage(message.mini(*resolvers))
}
