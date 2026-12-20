package dev.waterhashh.paperkit

import dev.waterhashh.paperkit.command.CommandRegistry
import dev.waterhashh.paperkit.menu.MenuListener
import org.bukkit.plugin.Plugin
import org.bukkit.plugin.java.JavaPlugin
import org.koin.core.Koin
import org.koin.core.KoinApplication
import org.koin.core.module.Module
import org.koin.dsl.binds
import org.koin.dsl.koinApplication
import org.koin.dsl.module

/**
 * Base class for plugins built on paper-kit.
 *
 * Every plugin gets its own isolated Koin container instead of the global one,
 * so two plugins using the kit never see each other's definitions.
 */
abstract class KitPlugin : JavaPlugin() {

    private var app: KoinApplication? = null

    val koin: Koin
        get() = checkNotNull(app) { "$name is not enabled" }.koin

    lateinit var commands: CommandRegistry
        private set

    protected open fun modules(): List<Module> = emptyList()

    protected open fun enable() {}

    protected open fun disable() {}

    final override fun onEnable() {
        val self = module {
            single { this@KitPlugin } binds arrayOf(Plugin::class, JavaPlugin::class)
        }
        val all = listOf(self) + modules()
        app = koinApplication { modules(all) }
        commands = CommandRegistry(this)
        MenuListener.register(this)
        enable()
    }

    final override fun onDisable() {
        try {
            disable()
        } finally {
            MenuListener.closeAll(this)
            if (::commands.isInitialized) commands.unregisterAll()
            app?.close()
            app = null
        }
    }

    inline fun <reified T : Any> get(): T = koin.get()
}
