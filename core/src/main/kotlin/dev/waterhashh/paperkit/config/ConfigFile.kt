package dev.waterhashh.paperkit.config

import com.charleskorn.kaml.Yaml
import com.charleskorn.kaml.YamlConfiguration
import kotlinx.serialization.KSerializer
import kotlinx.serialization.serializer
import org.bukkit.plugin.Plugin
import java.io.File
import java.util.logging.Level
import java.util.logging.Logger

/**
 * Typed YAML config backed by a kotlinx.serialization class.
 *
 * Missing file is created from defaults. After every load the file is written back,
 * so fields added in a new plugin version show up in old configs automatically.
 */
class ConfigFile<T : Any>(
    private val file: File,
    private val serializer: KSerializer<T>,
    private val logger: Logger,
    private val defaults: () -> T,
) {

    @Volatile
    var value: T = defaults()
        private set

    /**
     * Returns false if the file could not be parsed. In that case the previous value is kept
     * and the broken file is left untouched so the user can fix it.
     */
    fun load(): Boolean {
        if (!file.exists()) {
            value = defaults()
            save()
            return true
        }
        return try {
            value = yaml.decodeFromString(serializer, file.readText())
            save()
            true
        } catch (e: Exception) {
            logger.log(Level.SEVERE, "Failed to load ${file.name}, keeping previous values", e)
            false
        }
    }

    fun save() {
        file.parentFile?.mkdirs()
        file.writeText(yaml.encodeToString(serializer, value))
    }

    fun update(transform: (T) -> T) {
        value = transform(value)
        save()
    }

    private companion object {
        val yaml = Yaml(
            configuration = YamlConfiguration(
                encodeDefaults = true,
                strictMode = false,
            ),
        )
    }
}

inline fun <reified T : Any> Plugin.yamlConfig(
    fileName: String = "config.yml",
    noinline defaults: () -> T,
): ConfigFile<T> =
    ConfigFile(File(dataFolder, fileName), serializer(), logger, defaults).also { it.load() }
