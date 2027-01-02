# Здания и сооружения

Срез статических записей [Buildings](../src/main/java/com/solegendary/reignofnether/building/Buildings.java). Группа соответствует каталогу реализации. Кнопки строительства задаёт Factions.registerBuildings, поэтому варианты портала и нейтральные объекты не следует считать доступными каждому строителю. Пользовательские шаблоны зависят от мира.

Цена по ReignOfNetherCommonConfigs в порядке еда/дерево/руда/добавка лимита. HP — явное присваивание maxHealth, фактическая прочность зависит от состояния блоков. Перечислены прямые ссылки ProductionItems и добавления способностей в классе, включая условные. Функции по ru_ru.json могут отставать от кода. Прочерк означает отсутствие прямого значения.

Проверки построек показывают прямые вызовы hasFinishedBuilding в описании здания. Возможны альтернативные условия, исключения для пользовательских построек и другие проверки. Это ориентир для чтения кода, а не полная логическая формула.

## Жители

| Класс | ID | Цена | HP | Проверка построек | Производство и способности | Назначение |
|---|---|---|---| --- |---|---|
| [TownCentre](../src/main/java/com/solegendary/reignofnether/building/buildings/villagers/TownCentre.java) | town_centre | 0/350/250/10 | 380 | — | VILLAGER, SCOUT_DOG, SCOUT_CAT, RESEARCH_MILITIA_BOWS, callToArms, backToWork | Здание в центре вашего поселения, которая производит жителей. Только одна столица может производить рабочих в любое время. |
| [OakStockpile](../src/main/java/com/solegendary/reignofnether/building/buildings/villagers/OakStockpile.java) | oak_stockpile | 0/75/0/0 | 95 | TOWN_CENTRE, MAUSOLEUM | — | Хранилище для юнитов и игроков, чтобы сбрасывать ресурсы |
| [VillagerHouse](../src/main/java/com/solegendary/reignofnether/building/buildings/villagers/VillagerHouse.java) | villager_house | 0/90/0/10 | 175 | TOWN_CENTRE | — | Простой дом, дает 10 населения. |
| [WheatFarm](../src/main/java/com/solegendary/reignofnether/building/buildings/villagers/WheatFarm.java) | wheat_farm | 0/150/0/0 | — | TOWN_CENTRE | — | Пшеница на пищу, пересеивание расходует древесину. |
| [Watchtower](../src/main/java/com/solegendary/reignofnether/building/buildings/villagers/Watchtower.java) | watchtower | 0/100/75/0 | 240 | TOWN_CENTRE | — | Гарнизон с бонусом дальности. |
| [Barracks](../src/main/java/com/solegendary/reignofnether/building/buildings/villagers/Barracks.java) | barracks | 0/150/0/0 | 150 | TOWN_CENTRE | VINDICATOR, PILLAGER | Тренировочная база для Разбойников и Поборников |
| [Blacksmith](../src/main/java/com/solegendary/reignofnether/building/buildings/villagers/Blacksmith.java) | blacksmith | 0/100/300/0 | 300 | BARRACKS | IRON_GOLEM, RESEARCH_GOLEM_SMITHING, RESEARCH_SUPERIOR_BLACKSMITH, EQUIP_LEATHER_CHESTPLATE_INSTANCE, EQUIP_CHAINMAIL_CHESTPLATE | Кузница для создания военных улучшений и железных големов. Требуется Казарма. |
| [WitchHut](../src/main/java/com/solegendary/reignofnether/building/buildings/villagers/WitchHut.java) | witch_hut | 0/200/50/0 | 250 | BARRACKS | WITCH, RESEARCH_LINGERING_POTIONS, RESEARCH_HEALING_POTIONS, RESEARCH_WATER_POTIONS | Уютный домик, в котором живут Ведьмы; здесь также можно улучшать и изучать новые зелья. Требуются Казармы. |
| [ArcaneTower](../src/main/java/com/solegendary/reignofnether/building/buildings/villagers/ArcaneTower.java) | arcane_tower | 0/100/200/0 | 340 | BARRACKS | EVOKER, WINDCALLER | Магическая башня, в которой живут Призыватели ветра и Вызыватели. Требуется Казарма. |
| [Library](../src/main/java/com/solegendary/reignofnether/building/buildings/villagers/Library.java) | library | 0/300/100/0 | 125 | BARRACKS | RESEARCH_EVOKER_VEXES, RESEARCH_GRAND_LIBRARY, ENCHANT_MAIMING, ENCHANT_QUICK_CHARGE, ENCHANT_SHARPNESS, ENCHANT_MULTISHOT, ENCHANT_VIGOR, ENCHANT_GUST | Стол зачарования, окружённый книжными полками. Используется для исследований магических улучшений и зачаровывания оружия. Требуется Казарма. |
| [Castle](../src/main/java/com/solegendary/reignofnether/building/buildings/villagers/Castle.java) | castle | 0/400/300/0 | 800 | WITCH_HUT, BLACKSMITH, ARCANE_TOWER | RAVAGER, RESEARCH_RAVAGER_CAVALRY, RESEARCH_CASTLE_FLAG, promoteIllager | Гарнизон, разорители и повышение илладжеров. |
| [IronGolemBuilding](../src/main/java/com/solegendary/reignofnether/building/buildings/villagers/IronGolemBuilding.java) | iron_golem_building | 0/50/250/0 | — | BLACKSMITH | RESEARCH_GOLEM_SMITHING | Железный голем, которого можно построить в поле. Требуется исследование и активная Кузня |
| [CobbleColossusBuilding](../src/main/java/com/solegendary/reignofnether/building/buildings/villagers/CobbleColossusBuilding.java) | cobble_colossus_building | 0/0/0/0 | 200 | — | — | После завершения заменяется колоссом владельца. |
| [OakBridge](../src/main/java/com/solegendary/reignofnether/building/buildings/villagers/OakBridge.java) | oak_bridge | 0/100/0/0 | — | TOWN_CENTRE, MAUSOLEUM | — | Мост, построенный для пересечения водных преград. Должен быть соединён с землёй или другим мостом. Мост можно построить через лаву (но он не огнеупорен!) Мосты можно ремонтировать или атаковать любыми игроками. |
| [ShrineOfProsperity](../src/main/java/com/solegendary/reignofnether/building/buildings/villagers/ShrineOfProsperity.java) | shrine_of_prosperity | 0/125/50/0 | 240 | TOWN_CENTRE | ROYAL_GUARD, ROYAL_GUARD_REVIVE, ENCHANTER, ENCHANTER_REVIVE, GOLEM_SMITH, GOLEM_SMITH_REVIVE | Символ союза Жителей и Разбойников. Обучает новых и воскрешает павших Героев Жителей. |
| [VillagerMarket](../src/main/java/com/solegendary/reignofnether/building/buildings/villagers/VillagerMarket.java) | villager_market | 0/75/75/0 | 300 | — | RESEARCH_MARKET_UPGRADE_VILLAGER | Оживлённая городская площадь для покупки предметов за изумруды. Можно улучшить для покупки ресурсов за изумруды. |

## Монстры

| Класс | ID | Цена | HP | Проверка построек | Производство и способности | Назначение |
|---|---|---|---| --- |---|---|
| [Mausoleum](../src/main/java/com/solegendary/reignofnether/building/buildings/monsters/Mausoleum.java) | mausoleum | 0/350/250/10 | 460 | — | ZOMBIE_VILLAGER, BAT | Столица, набор работников и разведчиков, локальная ночь. |
| [SpruceStockpile](../src/main/java/com/solegendary/reignofnether/building/buildings/monsters/SpruceStockpile.java) | spruce_stockpile | 0/75/0/0 | — | TOWN_CENTRE, MAUSOLEUM | — | Место для хранения ресурсов для юнитов и игроков |
| [HauntedHouse](../src/main/java/com/solegendary/reignofnether/building/buildings/monsters/HauntedHouse.java) | haunted_house | 0/100/0/10 | 175 | MAUSOLEUM | — | Жуткий дом, увеличивает максимальное население. |
| [PumpkinFarm](../src/main/java/com/solegendary/reignofnether/building/buildings/monsters/PumpkinFarm.java) | pumpkin_farm | 0/200/0/0 | — | MAUSOLEUM | — | Добыча пищи без повторной посадки тыкв. |
| [DarkWatchtower](../src/main/java/com/solegendary/reignofnether/building/buildings/monsters/DarkWatchtower.java) | dark_watchtower | 0/100/75/0 | 240 | MAUSOLEUM | — | Гарнизон с бонусом дальности. |
| [Graveyard](../src/main/java/com/solegendary/reignofnether/building/buildings/monsters/Graveyard.java) | graveyard | 0/150/0/0 | 120 | MAUSOLEUM | ZOMBIE, HUSK, DROWNED, SKELETON, STRAY, BOGGED, RESEARCH_OVERFLOWING_GRAVEYARD, SetGraveyardReleaseOff, SetGraveyardReleaseOn | Поле мёртвых, на котором можно воскрешать зомби и скелетов |
| [Dungeon](../src/main/java/com/solegendary/reignofnether/building/buildings/monsters/Dungeon.java) | dungeon | 0/150/75/0 | 120 | GRAVEYARD | CREEPER, WRAITH | Пылающая клетка, содержащая силу для создания криперов и призраков. Требуется лаборатория. |
| [SpiderLair](../src/main/java/com/solegendary/reignofnether/building/buildings/monsters/SpiderLair.java) | spider_lair | 0/150/75/0 | 150 | GRAVEYARD | SPIDER, POISON_SPIDER | Шёлковая пещера для выращивания больших и ядовитых пауков. Требуется лаборатория. |
| [SlimePit](../src/main/java/com/solegendary/reignofnether/building/buildings/monsters/SlimePit.java) | slime_pit | 0/175/125/0 | 150 | GRAVEYARD | SLIME | Лужа вязкой зелёной слизи и водорослей, порождающая слизней. Требуется Кладбище |
| [Laboratory](../src/main/java/com/solegendary/reignofnether/building/buildings/monsters/Laboratory.java) | laboratory | 0/250/150/0 | 300 | MAUSOLEUM, GRAVEYARD | RESEARCH_HUSKS, RESEARCH_DROWNED, RESEARCH_STRAYS, RESEARCH_BOGGED, RESEARCH_SPIDER_JOCKEYS, RESEARCH_POISON_SPIDERS, RESEARCH_SPIDER_WEBS, RESEARCH_SLIME_CONVERSION, RESEARCH_LAB_LIGHTNING_ROD, RESEARCH_POSSESSION, RESEARCH_SILVERFISH, RESEARCH_SCULK_AMPLIFIERS, RESEARCH_MASS_BURIAL, CallLightning | Зловещая лаборатория для исследования новых технологий на основе уже построенных зданий. Требуется Кладбище |
| [Stronghold](../src/main/java/com/solegendary/reignofnether/building/buildings/monsters/Stronghold.java) | stronghold | 0/400/300/0 | 800 | LABORATORY, SPIDER_LAIR, DUNGEON, SLIME_PIT | WARDEN | Гарнизон и наём хранителя, локальная ночь. |
| [SpruceBridge](../src/main/java/com/solegendary/reignofnether/building/buildings/monsters/SpruceBridge.java) | spruce_bridge | 0/100/0/0 | — | TOWN_CENTRE, MAUSOLEUM | — | Мост для пересечения водных преград. Должен быть соединён с сушей или другим мостом. Можно строить над лавой (но не огнестойкий!) Мосты можно ремонтировать или атаковать всем. |
| [SculkCatalyst](../src/main/java/com/solegendary/reignofnether/building/buildings/monsters/SculkCatalyst.java) | sculk_catalyst | 0/125/0/12 | 75 | MAUSOLEUM | Sacrifice | Распространение скалка при гибели юнитов, локальная ночь. |
| [AltarOfDarkness](../src/main/java/com/solegendary/reignofnether/building/buildings/monsters/AltarOfDarkness.java) | altar_of_darkness | 0/125/50/0 | 240 | MAUSOLEUM | NECROMANCER, NECROMANCER_REVIVE, WRETCHED_WRAITH, WRETCHED_WRAITH_REVIVE | Источник темной энергии для проявления ужасов тьмы. Обучает новых и воскрешает павших Героев Монстров. |
| [MonsterMarket](../src/main/java/com/solegendary/reignofnether/building/buildings/monsters/MonsterMarket.java) | monster_market | 0/75/75/0 | — | — | RESEARCH_MARKET_UPGRADE_MONSTERS | Тёмное устройство для превращения изумрудов в предметы. Можно улучшить для покупки ресурсов за изумруды. |

## Пиглины

| Класс | ID | Цена | HP | Проверка построек | Производство и способности | Назначение |
|---|---|---|---| --- |---|---|
| [CentralPortal](../src/main/java/com/solegendary/reignofnether/building/buildings/piglins/CentralPortal.java) | central_portal | 0/350/250/10 | 380 | — | GRUNT, BABY_HOGLIN, STRIDER | Основной портал для доставки пиглинов-батраков из Незера. Только одна столица может производить рабочих в любое время. |
| [PortalBasic](../src/main/java/com/solegendary/reignofnether/building/buildings/piglins/PortalBasic.java) | portal_basic | 0/75/0/0 | — | CENTRAL_PORTAL | RESEARCH_PORTAL_FOR_CIVILIAN, RESEARCH_PORTAL_FOR_MILITARY, RESEARCH_PORTAL_FOR_TRANSPORT | Обсидиановый портал для распространения адских блоков. Можно улучшить для различных функций. Можно построить в обычном мире, но с пониженной скоростью. |
| [PortalPocket](../src/main/java/com/solegendary/reignofnether/building/buildings/piglins/PortalPocket.java) | portal_pocket | 0/75/0/15 | 50 | CENTRAL_PORTAL | — | Крошечный портал, который помещается в кармане. Используется для быстрого распространения незер-местности. |
| [PortalCivilian](../src/main/java/com/solegendary/reignofnether/building/buildings/piglins/PortalCivilian.java) | portal_civilian | 0/75/0/15 | — | — | RESEARCH_RESOURCE_CAPACITY, RESEARCH_ITEM_BACKPACKS | Добавляет лимит и открывает хозяйственные исследования. |
| [PortalMilitary](../src/main/java/com/solegendary/reignofnether/building/buildings/piglins/PortalMilitary.java) | portal_military | 0/75/0/0 | — | — | BRUTE, HEADHUNTER, MARAUDER, HOGLIN, BLAZE, WITHER_SKELETON, MAGMA_CUBE, GHAST | Набор войск с проверками вспомогательных зданий. |
| [PortalTransport](../src/main/java/com/solegendary/reignofnether/building/buildings/piglins/PortalTransport.java) | portal_transport | 0/75/0/0 | — | — | ConnectPortal, GotoPortal, DisconnectPortal | Соединение порталов и переход между ними. |
| [NetherwartFarm](../src/main/java/com/solegendary/reignofnether/building/buildings/piglins/NetherwartFarm.java) | netherwart_farm | 0/150/0/0 | — | CENTRAL_PORTAL | — | Еда из адского нароста, пересадка расходует дерево. |
| [Bastion](../src/main/java/com/solegendary/reignofnether/building/buildings/piglins/Bastion.java) | bastion | 0/175/150/0 | 320 | PORTAL_BASIC | RESEARCH_BRUTE_SHIELDS, RESEARCH_GREEDY_TRIDENTS, RESEARCH_HEAVY_FLAILS | Гарнизон и доступ к мародёрам у военных порталов. |
| [HoglinStables](../src/main/java/com/solegendary/reignofnether/building/buildings/piglins/HoglinStables.java) | hoglin_stables | 0/150/50/0 | 150 | PORTAL_BASIC | RESEARCH_HOGLIN_CAVALRY | Укрытие для содержания хоглинов в обычном мире, позволяющее их производство у военных порталов. Требуется Базовый Портал. |
| [FlameSanctuary](../src/main/java/com/solegendary/reignofnether/building/buildings/piglins/FlameSanctuary.java) | flame_sanctuary | 0/150/200/0 | 150 | HOGLIN_STABLES | RESEARCH_BLAZE_FIREWALL, RESEARCH_SEARING_SKIES | Пылающие колонны из лавы и кирпича для содержания ифритов, позволяющее их производство у военных порталов. Требуются загоны для хоглинов. |
| [WitherShrine](../src/main/java/com/solegendary/reignofnether/building/buildings/piglins/WitherShrine.java) | wither_shrine | 0/150/200/0 | 150 | BASTION | RESEARCH_WITHER_CLOUDS, RESEARCH_FIRE_RESISTANCE | Тёмный храм, посвящённый силе визеров. Позволяет производство визер-скелетов у военных порталов. Требуется Бастион. |
| [BasaltSprings](../src/main/java/com/solegendary/reignofnether/building/buildings/piglins/BasaltSprings.java) | basalt_springs | 0/150/200/0 | 150 | BASTION | RESEARCH_CUBE_MAGMA | Искусственная базальтовая дельта, позволяющая магмовым кубам оставаться теплыми в обычном мире, что позволяет производить их в военных порталах Требуется Бастион |
| [Fortress](../src/main/java/com/solegendary/reignofnether/building/buildings/piglins/Fortress.java) | fortress | 0/400/300/0 | 800 | FLAME_SANCTUARY, BASALT_SPRINGS, WITHER_SHRINE | RESEARCH_ADVANCED_PORTALS, RESEARCH_BLOODLUST, RESEARCH_SOUL_FIREBALLS | Открывает гастов в военном портале и исследования. |
| [BlackstoneBridge](../src/main/java/com/solegendary/reignofnether/building/buildings/piglins/BlackstoneBridge.java) | blackstone_bridge | 0/0/100/0 | — | CENTRAL_PORTAL | — | Мост для пересечения водных или лавовых преград. Должен быть соединён с сушей или другим мостом. Мосты можно ремонтировать или атаковать всем. |
| [InfernalPortal](../src/main/java/com/solegendary/reignofnether/building/buildings/piglins/InfernalPortal.java) | infernal_portal | 0/125/50/0 | 240 | CENTRAL_PORTAL | PIGLIN_MERCHANT, PIGLIN_MERCHANT_REVIVE, WILDFIRE, WILDFIRE_REVIVE, WITHERBORN, WITHERBORN_REVIVE | Украшенный портал, предназначенный для чемпионов Нижнего мира. Обучает новых и воскрешает павших героев пиглинов. |
| [PiglinMarket](../src/main/java/com/solegendary/reignofnether/building/buildings/piglins/PiglinMarket.java) | piglin_market | 0/75/75/0 | — | — | RESEARCH_MARKET_UPGRADE_PIGLINS | Портал, связанный с торговыми путями Незера для свободного обмена предметами и изумрудами между измерениями. Можно улучшить для покупки ресурсов за изумруды. |

## Нейтральные

| Класс | ID | Цена | HP | Проверка построек | Производство и способности | Назначение |
|---|---|---|---| --- |---|---|
| [Beacon](../src/main/java/com/solegendary/reignofnether/building/buildings/neutral/Beacon.java) | beacon | 0/500/500/0 | 500 | CASTLE, STRONGHOLD, FORTRESS | RESEARCH_BEACON_LEVEL_1, RESEARCH_BEACON_LEVEL_2, RESEARCH_BEACON_LEVEL_3, RESEARCH_BEACON_LEVEL_4, RESEARCH_BEACON_LEVEL_5, BeaconWealth, BeaconHaste, BeaconRegeneration, BeaconResistance, BeaconStrength | Великая каменная пирамида, которую можно улучшить для создания аур. Удержание полностью улучшенного маяка достаточно долго приносит победу. Одновременно может существовать только один маяк Требуется Замок, Цитадель или Крепость |
| [CapturableBeacon](../src/main/java/com/solegendary/reignofnether/building/buildings/neutral/CapturableBeacon.java) | capturable_beacon | — | — | — | — | Пирамида, дарующая разнообразные мощные ауры. Удержание его достаточно долго приносит победу. (Полностью улучшенный, неразрушимый и захватываемый) |
| [EndPortal](../src/main/java/com/solegendary/reignofnether/building/buildings/neutral/EndPortal.java) | end_portal | — | — | — | ENDERMAN | Таинственный портал, который может производить существ из измерения Края. |
| [HealingFountain](../src/main/java/com/solegendary/reignofnether/building/buildings/neutral/HealingFountain.java) | healing_fountain | — | — | — | — | Волшебный источник воды, который восстанавливает всех ближайших юнитов. |
| [NeutralTransportPortal](../src/main/java/com/solegendary/reignofnether/building/buildings/neutral/NeutralTransportPortal.java) | neutral_transport_portal | — | — | — | — | Портал, который любой может использовать для телепортации юнитов к другому подключенному порталу. |

## Общие

| Класс | ID | Цена | HP | Проверка построек | Производство и способности | Назначение |
|---|---|---|---| --- |---|---|

## Как читать зависимости

- Цепочка жителей видна в getBuildButton у Barracks и Blacksmith. Завершённый TownCentre открывает казарму, казарма открывает кузницу. Условия обучения и читов могут менять доступность. IronGolemBuilding проверяет GOLEM_SMITHING, само исследование производится в Blacksmith.
- У монстров Graveyard управляет выпуском накопленных войск. Отдельные формы задаются исследованиями Laboratory. У пиглинов PortalBasic преобразуется через исследования. Часть войск PortalMilitary зависит от других зданий, поэтому сам список производства не равен доступному набору.
- Beacon и CapturableBeacon имеют разные ID. Второй привязан к NEUTRAL. Общие функции могут приходить из родительского класса или placement. Мосты и фермы зависят от местности.
- У CobbleColossusBuilding.onBuilt сервер удаляет временную конструкцию, создаёт колосса и передаёт владельца. Для контроля стоимости проверить также BuildCobbleColossus. Цена структуры и цена сущности описывают разные операции.
