package dev.waterhashh.paperkit.demo

import kotlinx.serialization.Serializable

@Serializable
data class DemoConfig(
    val messages: Messages = Messages(),
    val kits: List<KitEntry> = listOf(
        KitEntry(
            id = "starter",
            name = "<green>Новичок",
            icon = "STONE_PICKAXE",
            cooldownSeconds = 600,
            items = listOf(
                ItemEntry("STONE_SWORD"),
                ItemEntry("STONE_PICKAXE"),
                ItemEntry("STONE_AXE"),
                ItemEntry("BREAD", 16),
            ),
        ),
        KitEntry(
            id = "miner",
            name = "<aqua>Шахтёр",
            icon = "IRON_PICKAXE",
            cooldownSeconds = 1800,
            items = listOf(
                ItemEntry("IRON_PICKAXE"),
                ItemEntry("TORCH", 32),
                ItemEntry("COOKED_BEEF", 8),
            ),
        ),
        KitEntry(
            id = "warrior",
            name = "<red>Воин",
            icon = "IRON_SWORD",
            cooldownSeconds = 3600,
            items = listOf(
                ItemEntry("IRON_SWORD"),
                ItemEntry("SHIELD"),
                ItemEntry("IRON_CHESTPLATE"),
                ItemEntry("GOLDEN_APPLE", 2),
            ),
        ),
    ),
)

@Serializable
data class KitEntry(
    val id: String,
    val name: String,
    val icon: String,
    val cooldownSeconds: Long = 0,
    val items: List<ItemEntry> = emptyList(),
)

@Serializable
data class ItemEntry(
    val material: String,
    val amount: Int = 1,
)

@Serializable
data class Messages(
    val menuTitle: String = "<dark_gray>Наборы",
    val received: String = "<green>Ты получил набор <kit><green>.",
    val cooldown: String = "<red>Набор <kit> <red>будет доступен через <white><time>",
    val given: String = "<green>Набор <kit> <green>выдан игроку <white><player>",
    val reloaded: String = "<green>Конфиг перезагружен, наборов: <white><count>",
    val reloadFailed: String = "<red>Ошибка в config.yml, подробности в консоли.",
    val unknownKit: String = "<red>Набор <white><input> <red>не найден.",
    val iconReady: String = "<gray>Нажми, чтобы получить",
    val iconCooldown: String = "<gray>Доступен через <white><time>",
)
