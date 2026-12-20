package dev.waterhashh.paperkit.command

/** MiniMessage templates used by the framework itself. Plugins can replace any of them. */
class CommandMessages(
    var noPermission: String = "<red>You don't have permission to do this.",
    var playersOnly: String = "<red>Only players can use this command.",
    var usage: String = "<red>Usage: <gray><usage>",
    var invalidArgument: String = "<red>'<input>' is not a valid <name>.",
    var unknownSubcommand: String = "<red>Unknown subcommand. Available: <gray><list>",
    var internalError: String = "<red>Something went wrong, check the console.",
)
