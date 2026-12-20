# paper-kit

Небольшой набор инструментов на Kotlin для плагинов под Paper. Вырос из кода, который я раз за разом копировал из проекта в проект: регистрация команд, меню, конфиги, связка сервисов.

- команды на аннотациях с автодополнением, правами и проверкой аргументов
- меню на инвентарях, в том числе постраничные
- типизированные YAML-конфиги на kotlinx.serialization
- DI через Koin, у каждого плагина свой изолированный контейнер

Paper 1.21.11, Java 21, Kotlin 2.1.

## Модули

| Модуль | Что внутри |
|---|---|
| `core` | сам фреймворк |
| `example` | демо-плагин наборов предметов (`/kits`), собранный на `core` |

## Быстрый старт

```kotlin
class MyPlugin : KitPlugin() {

    override fun modules() = listOf(module {
        single { get<Plugin>().yamlConfig("config.yml") { MyConfig() } }
        single { HomeService(get()) }
    })

    override fun enable() {
        commands.register(HomeCommand(get()))
    }
}
```

`onEnable` и `onDisable` закрыты: вместо них `enable()` и `disable()`. Koin, команды и меню поднимаются и выключаются базовым классом, при выключении плагина открытые меню закрываются, а команды снимаются с сервера.

## Команды

```kotlin
@Command("home", permission = "myplugin.home")
class HomeCommand(private val homes: HomeService) {

    @Default
    fun teleport(player: Player, @Optional name: String?) {
        val home = homes.find(player, name ?: "home") ?: fail("<red>Дом не найден")
        player.teleportAsync(home)
    }

    @Subcommand("set")
    fun set(player: Player, @Greedy name: String) { ... }

    @Subcommand("give", permission = "myplugin.home.admin")
    fun give(sender: CommandSender, target: Player, amount: Int) { ... }
}
```

- первый параметр это отправитель. Если там `Player`, команда автоматически становится только для игроков
- остальные параметры парсятся по типу, usage собирается из их имён: `/home give <target> <amount>`
- `@Optional` для необязательных (параметр должен быть nullable), `@Greedy` забирает остаток строки
- `fail(...)` прерывает команду и показывает сообщение игроку

Из коробки есть `String`, `Int`, `Long`, `Double`, `Boolean`, `Player`, `World`, `Material`. Свой тип регистрируется так:

```kotlin
commands.arguments.register(object : ArgumentType<Warp> {
    override val displayName = "warp"
    override fun parse(sender: CommandSender, input: String) = warps.find(input)
    override fun suggest(sender: CommandSender, input: String) = warps.names()
})
```

Тексты ошибок лежат в `commands.messages`, их можно переопределить (в демо они переведены на русский).

## Меню

```kotlin
menu("<dark_gray>Настройки", rows = 3) {
    border(item(Material.GRAY_STAINED_GLASS_PANE) { name(" ") })

    set(13, item(Material.COMPASS) { name("<yellow>Телепорт на спавн") }) {
        player.teleportAsync(player.world.spawnLocation)
    }
}.open(player)
```

Все клики в меню отменяются, предметы забрать нельзя. Для длинных списков есть `PagedMenu`: отдаёшь ему список и функцию иконки, страницы и стрелки он делает сам. Пример в `KitMenu`.

## Конфиги

```kotlin
@Serializable
data class MyConfig(
    val spawnRadius: Int = 100,
    val messages: Messages = Messages(),
)

val config = plugin.yamlConfig("config.yml") { MyConfig() }
config.value.spawnRadius
```

Если файла нет, он создаётся со значениями по умолчанию. После каждой загрузки файл перезаписывается, поэтому новые поля из обновления плагина сами появляются в старых конфигах. Если в YAML ошибка, `load()` вернёт `false`, старые значения останутся, а файл не тронется.

## Сборка и запуск

```
./gradlew build
```

Готовый jar демо-плагина будет в `example/build/libs`. Kotlin, Koin и Kaml в jar не вшиваются: сервер скачивает их сам по списку `libraries` из `plugin.yml`, поэтому jar весит считанные килобайты.

Поднять тестовый сервер с демо-плагином:

```
./gradlew :example:runServer
```

Paper скачается автоматически, сервер появится в `example/run`.

## Лицензия

MIT
