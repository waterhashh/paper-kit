package dev.waterhashh.paperkit.demo

import dev.waterhashh.paperkit.KitPlugin
import dev.waterhashh.paperkit.config.yamlConfig
import dev.waterhashh.paperkit.demo.kit.CooldownService
import dev.waterhashh.paperkit.demo.kit.KitArgument
import dev.waterhashh.paperkit.demo.kit.KitService
import org.bukkit.plugin.Plugin
import org.koin.core.module.Module
import org.koin.dsl.module

class DemoPlugin : KitPlugin() {

    override fun modules(): List<Module> = listOf(demoModule)

    override fun enable() {
        val kits = get<KitService>()

        commands.arguments.register(KitArgument(kits))
        commands.messages.invalidArgument = "<red>Неверное значение <white><input><red>, ожидается <name>."
        commands.messages.noPermission = "<red>Недостаточно прав."
        commands.messages.playersOnly = "<red>Команда доступна только игрокам."
        commands.messages.usage = "<red>Использование: <gray><usage>"
        commands.register(get<KitsCommand>())

        logger.info("Loaded ${kits.kits.size} kits")
    }
}

private val demoModule = module {
    single { get<Plugin>().yamlConfig("config.yml") { DemoConfig() } }
    single { CooldownService() }
    single { KitService(get(), get(), get<Plugin>().logger) }
    single { KitsCommand(get(), get()) }
}
