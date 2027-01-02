# Техническая архитектура

Корень ссылок на классы — [src/main/java/com/solegendary/reignofnether](../src/main/java/com/solegendary/reignofnether). В нём 1053 файла Java. Код организован по подсистемам. У каждой могут быть собственные события, сообщения и сохранения. Отдельного независимого симулятора матча в дереве не обнаружено.

## Сборка и загрузка

| Источник | Зафиксированная конфигурация | Назначение |
|---|---|---|
| [build.gradle](../build.gradle), [wrapper](../gradle/wrapper/gradle-wrapper.properties) | Java 17, Gradle 7.6.5, ForgeGradle 5.1.77 | Сборка, reobfJar, профили client, server, data |
| [mods.toml](../src/main/resources/META-INF/mods.toml) | Minecraft [1.20.1,1.21), Forge [47,), обе стороны | Сборка фактически использует 1.20.1-47.4.0. Остальные комбинации не проверены |
| buildscript, minecraft | Librarian 1.2.0.7-dev-SNAPSHOT, Parchment 2023.09.03-1.20.1, MixinGradle 0.7.38, Mixin processor 0.8.5 | Имена, преобразование классов, refmap. См. META-INF/accesstransformer.cfg и reignofnether.mixins.json |
| dependencies | JetBrains annotations 20.1.0, JUnit Jupiter 5.9.2 | Обе через implementation, тесты запускаются JUnit Platform |
| relocatedEssentialPartnerModJar | Shadow 7.1.2, gg.essential:partner-mod-integration-1.20.1-forge:1.0.2 | Смена пакета, включение в JAR, второй конфиг mixin в манифесте |

Репозитории Maven Forge, Sponge, Central, CurseMaven и Essential перечислены в скрипте. Наличие репозитория или свойства dpanvil_version в gradle.properties само по себе не означает подключённую зависимость. На этапе 1 версии закреплены по фактической сборке. Артефакты Parchment доступны через Sponge. Для Librarian остаётся риск изменения SNAPSHOT. Испытания [qa/](../qa/README.md) подключают наблюдателей через MOD_CLASSES, вне src/main и игрового JAR.

## От загрузки до матча

1. [ReignOfNether.java](../src/main/java/com/solegendary/reignofnether/ReignOfNether.java) связывает шины событий, DistExecutor, конфигурацию и FMLCommonSetupEvent. В registrars/ находятся ServerEventRegistrar, ClientEventRegistrar, EntityRegistrar, AttributeRegistrar, PacketHandler и реестры ресурсов. Физический клиент может содержать логический сервер.
2. [ReignOfNetherRegistries](../src/main/java/com/solegendary/reignofnether/api/ReignOfNetherRegistries.java) объявляет BUILDING, PRODUCTION_ITEM, FACTIONS и DATA_TYPE. Buildings и ProductionItems регистрируют объекты по ResourceLocation. Factions связывает их с сущностями, кнопками и волнами. CustomButton.CODEC и CustomButtonMappingManager дают отдельный путь через наборы данных. Большая часть баланса и действий остаётся в Java.
3. Выбор режима, стартовой позиции и игрока проходит через gamemode/, matchstart/, startpos/ и player/. RTSPlayer хранит состояние участника. Имена владельцев используются в приказах, экономике и сохранениях, ID сущностей нужны клиенту во время матча.
4. Клиентский HUD формирует UnitAction. UnitActionServerboundPacket.handle ставит работу в очередь, сверяет отправителя с владельцем и исключениями для союзников и песочницы. UnitServerEvents.addActionItem передаёт действие в обработку. UnitActionItem и цели моба исполняют приказ. Реплики возвращаются через unit/packets/. См. [ограничения проверок](TECHNICAL_DEBT.md).
5. Другая цепочка проходит через BuildingProductionServerboundPacket, ProductionPlacement, ActiveProduction и ProductionItem.onComplete. Результатом может быть сущность или исследование. Состояние экземпляра здания отделено от общей записи Building. Серверные изменения должны пережить сохранение и синхронизироваться с новым клиентом.

## Границы совместимости

PacketHandler формирует SimpleChannel reignofnether:main, сверяет версию мода через equals и назначает индексы последовательно. Отдельно ReignOfNether.init получает канал рукопожатия Forge через отражение и пытается добавить S2CReset с ID 98. При отсутствии ожидаемых полей метод выходит до дальнейшей регистрации. Проверять подключение к выделенному серверу и повторный вход после смены мира.

Многие хранилища статические. При закрытии мира важны ServerStoppedEvent и PlayerClientEvents.resetAll. Снимки тумана, SavedData, NBT сущностей и rtsmap.json имеют разные жизненные циклы. Для переноса мира нужны все соответствующие данные. Подробнее в [системах](GAME_SYSTEMS.md).
