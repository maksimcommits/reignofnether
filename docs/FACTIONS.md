# Фракции

Источники — [Faction](../src/main/java/com/solegendary/reignofnether/faction/Faction.java), [Factions](../src/main/java/com/solegendary/reignofnether/faction/Factions.java), [инструкция проекта](../src/main/java/com/solegendary/reignofnether/faction/New%20Faction.md). В Classic три стандартных варианта. Количество ниже соответствует прямым регистрациям сущностей, включая особые формы.

| ID | Число | Работник, разведчик, столица | Развитие и волны |
|---|---:|---|---|
| villagers | 17 | Villager, ScoutDog, TownCentre | Ополчение, Blacksmith и Library для снаряжения, гарнизоны и големы. IllagerWaveSpawner |
| monsters | 20 | ZombieVillager, Bat, Mausoleum | Локальная ночь, резерв Graveyard, формы нежити через Laboratory, скалк. MonsterWaveSpawner |
| piglins | 15 | Grunt, BabyHoglin, CentralPortal | Специализация PortalBasic, разблокировка состава PortalMilitary другими зданиями, транспорт. PiglinWaveSpawner |
| neutral | 7 | Нет стандартной тройки | Enderman, PolarBear, GrizzlyBear, Panda, Wolf, Llama, Bee. Объекты CapturableBeacon, HealingFountain, EndPortal и NeutralTransportPortal |
| random | — | Служебный выбор | Нет собственной производственной цепочки |
| none | — | Отсутствие фракции | Служебное значение |

Factions.register проверяет hasCubeMap для CLASSIC_FACTIONS, playable для PLAYABLE_FACTIONS и наличие spawnWave для SURVIVAL_FACTIONS. У neutral отключён кубический фон, но сохранено playable по умолчанию. У random и none отключены оба признака. Простая итерация PLAYABLE_FACTIONS не воспроизводит выбор Classic. У piglins два вызова setSpawnWave, второй заменяет первый.

## Герои и связи

| Фракция | Место найма и воскрешения | Классы HeroUnit |
|---|---|---|
| Жители | ShrineOfProsperity | RoyalGuardUnit, EnchanterUnit, GolemSmithUnit |
| Монстры | AltarOfDarkness | NecromancerUnit, WretchedWraithUnit |
| Пиглины | InfernalPortal | PiglinMerchantUnit, WildfireUnit, WitherbornUnit |

Фракция описывает значки, музыку, условие для CustomBuilding, наборы кнопок и функцию волн. Прямые поля buildableByVillagers, buildableByMonsters, buildableByPiglins ограничивают переносимость пользовательских построек. Союз и право управления проверяет AlliancesServerEvents отдельно от выбора расы.

[Характеристики и навыки](UNITS.md) · [Производство](BUILDINGS.md) · [Улучшения](TECHNOLOGIES.md)
