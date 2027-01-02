# Игровые системы

Пути даны от [пакета мода](../src/main/java/com/solegendary/reignofnether). Здесь приведён статический разбор. Фактические результаты испытаний этапа 1 выделены в [QA](QA.md). Значения конфигурации, наборы данных и сценарий могут менять поведение.

## Управление, бой и ИИ

- **Приказы.** UnitClientEvents, cursor/, hud/ControlGroup и keybinds/ связывают выбор, горячие клавиши и цели. Ctrl с цифрой назначает группу собственных юнитов или построек, цифра выбирает её. UnitFormations, FormationDragMove и goals/GroupPace отвечают за построение и темп. В UnitServerEvents разделены очереди быстрых и медленных действий и отправка формаций по тикам. При смене приказа проверять отмену старой цели.
- **Бой.** unit/UnitAction различает ATTACK, ATTACK_BUILDING, ATTACK_MOVE, ATTACK_GROUND, HOLD и FOLLOW. interfaces/AttackerUnit и RangedAttackerUnit работают с SelectedTargetGoal, MeleeAttackUnitGoal, MeleeAttackBuildingGoal, UnitBowAttackGoal, UnitCrossbowAttackGoal и RangedAttackGroundGoal. Тип цели влияет на применимую атаку. Стрельба, подготовка удара, броня, эффекты и дальность меняют фактический результат. У PillagerUnit в осаде есть минимальная дистанция 6 и отдельная баллистика.
- **Поиск врага.** EnemySearchBehaviour и Relationship задают поведение и отношения. targeting/EntityTargetIndex группирует цели по владельцу, фракции и признакам сущности, DynamicTargetTree поддерживает пространственный поиск. Смена владельца и выгрузка сущности требуют обновления индекса. Автопоиск и сценарные волны не подтверждают наличие стратегического бота, принимающего решения о расходах, экспансии и составе армии.
- **Способности.** ability/Abilities связывает Ability и клавишу, клонирует наборы для экземпляров. В unit/units находятся карты перезарядки и зарядов. Отдельные AbilityServerboundPacket и BuildingAbilityServerboundPacket обслуживают юниты и строения. Примеры сочетаний — MountSpider с исследованием всадников, Possess и PossessSpellGoal, SonicBoom и скалк. Условные кнопки, автоприменение и фактическое исполнение проверять раздельно.
- **Герои.** HeroUnit содержит MAX_LEVEL 10, опыт и запись в NBT. hero/HeroExperienceOrb, HeroServerEvents и HeroAbility обслуживают прогрессию, ранги и ману. HeroProductionItem и ReviveHeroProductionItem связывают героя с очередью. Инвентарь синхронизируется ItemClientboundPacket. Проверить сохранение навыков, вещей и владельца после смерти, воскрешения и перезахода.

## Экономика и база

ResourcesServerEvents задаёт базовые STARTING_FOOD/WOOD/ORE 150/500/300, для READIED 150/150/50, отдельные величины для обучения и песочницы. Resources содержит также emerald, в ResourceName есть NONE. Изумруд предметом и блок руды имеют разные записи ResourceSources. ResourceCostConfigEntry разделяет цену, длительность, потребление населения и добавку лимита. ResourceCosts связывает записи с ReignOfNetherCommonConfigs, ClientboundSyncResourceCostPacket передаёт настройки клиенту.

WorkerUnit, GatherResourcesGoal и ReturnResourcesGoal связывают поиск источника, перенос и сдачу в подходящее здание. ResourceIndexEvents обновляет ResourceIndex при изменениях мира. Проверять уничтожение склада во время возврата и смену цели во время добычи. Запас игрока и груз работника существуют отдельно.

BuildingPlaceButton и BuildingClientEvents дают предварительный выбор. BuildingValidators, BuildingServerboundPacket и BuildingServerEvents обслуживают размещение. BuildingUtils переводит шаблон в координаты мира, BuildRepairGoal строит и ремонтирует. В BuildingPlacement.getHealth участвуют размещённые и частично разрушенные блоки, достигнутый максимум и порог разрушения. getMaxHealth учитывает режим заданной прочности. Перестройка рельефа меняет и проходимость, и видимость. Очереди производства, гарнизон GarrisonGoal, NetherZone и пользовательские CustomBuilding требуют проверки при уничтожении здания.

## Движение и мир

MoveToTargetBlockGoal, FlyingMoveToTargetGoal и unit/controls/ разделяют движение по земле и воздуху. В unit/pathfinding/RtsPathfinder.requestPath незагруженный старт или финиш даёт пустой результат. Для загруженных проверяются размер, высота, огонь и лазание пауков, цель привязывается к доступной ячейке. PathfinderWorkerPool принимает задачу, ChunkSnapshot и WalkabilityGrid отделяют данные мира от GridAStar и FlyingAStar. Без инициализированного пула предусмотрен резервный путь. PathConverter и PathCallback связывают результат с движением. Проверять устаревшие маршруты после возведения стены и смены приказа. UnitChunkTickets поддерживает загрузку вокруг войск. Основной обработчик UnitServerEvents.onWorldTick ограничен Overworld.

## Камера, интерфейс и видимость

OrthoviewClientEvents управляет панорамированием и масштабом (10–90, исходно 30, шаг клавиши 5 и колеса 1). CursorClientEvents и HUD должны использовать одну проекцию. HudClientEvents, PortraitRendererUnit, PortraitRendererBuilding, GlobalProductionQueueRenderer и hud/buttons/ отображают выбор и очередь. При изменении масштаба проверить границы клика, выделение за HUD и клавиши при открытом поле ввода.

FogOfWarServerEvents вычисляет видимость и маршрутизирует сообщения. FogChunkSnapshot сохраняет представление территории в границах мира. FogChunkRequestServerboundPacket, FogChunksClientboundPacket и FrozenChunkClientboundPacket обслуживают выдачу и заморозку. На клиенте FogOfWarClientEvents и FogTintingBakedModel управляют отображением, mixin/fogofwar/TrackedEntityMixin вмешивается в отслеживание сущностей. MinimapClientEvents и MinimapViewQuadRenderer показывают карту и область камеры, MapMarker-пакеты передают отметки. Проверять скрытого противника одновременно в мире, на карте и при переподключении. Затемнение само по себе не гарантирует фильтрацию всех данных.

## Режимы и завершение

| GameMode | Механизм | Условия и границы |
|---|---|---|
| CLASSIC | PlayerServerEvents, BuildingPlacement, UnitServerEvents, AlliancesServerEvents | В ветке уничтожения вне песочницы ноль завершённых построек вызывает defeat. Есть проверка потери всех сил и сдача. Победа оставшегося игрока или союзников зависит от состава матча |
| CLASSIC с маяком | RTSPlayer.beaconOwnerTicks, Beacon.getTicksToWin, beaconVictory | При достижении порога удержания победа владельца и союзников. Это вариант Classic |
| SURVIVAL | SurvivalServerEvents, Wave, WavePortal, spawners/ | Волны зависят от сложности и фракции. В таблице 30 волн. getWave при превышении возвращает последнюю, поэтому автоматическая победа после 30-й не установлена |
| SANDBOX | sandbox/SandboxServer, custombuilding/, startpos/ | Права редактора, размещение нейтральных объектов и настройка карты. Обычный критерий потери зданий имеет исключение |
| SCENARIO | ScenarioServerEvents, ScenarioRole, ScenarioRoleSaveData | Роль хранит команду, NPC, ресурсы и фракцию. Условия зависят от карты. CommandsServerEvents.victoryPlayer реализует rtsapi-victory через поражение противников |
| NONE | GameMode.java | Служебное значение пакетов |

TutorialStage и TutorialClientEvents управляют этапами подсказок и доступом к кнопкам. RTSMapInfoLoader читает rtsmap.json из корня мира через Gson и допускает отсутствие файла. Метаданные сами не генерируют сбалансированную карту.

## Сеть и сохранение

Маршрут команды разобран в [архитектуре](ARCHITECTURE.md). Для репликации используются SynchedEntityData (например, владелец и роль PillagerUnit), UnitSyncClientboundPacket, отдельные пакеты работников и навыков. VirtualUnit хранит сокращённую запись с ID и геометрией. При повторном входе проверять совпадение реплики с сервером, особенно после UnitConvertClientboundPacket.

| Хранилища SavedData | Что восстанавливать вместе |
|---|---|
| player/RTSPlayerSaveData, resources/ResourcesSaveData, research/ResearchSaveData | Участники, баланс и исследования владельца. В researchItems читаются researchKey и старый researchName |
| building/BuildingSaveData, NetherZoneSaveData, custombuilding/CustomBuildingSaveData | Постройки, зоны и пользовательские определения. Ключ основной записи saved-building-data |
| unit/HeroUnitSaveData, TargetResourcesSaveData | Данные героев и цели добычи вместе с NBT сущностей |
| gamerules/GameruleSaveData, startpos/StartPosSaveData, scenario/ScenarioRoleSaveData | Настройки мира, стартовые позиции и роли |
| survival/SurvivalSaveData, tutorial/TutorialSaveData | Прогресс волн и обучения |

Наличие сериализатора не доказывает восстановление каждого поля. Сравнить после сохранения и загрузки владельцев, очереди, груз и связи по ключам. Не переносить временные сетевые ID между сессиями.

## Представление

EntityRegistrar и ClientModEvents связывают сущности с клиентским представлением. unit/modelling/models, layers, renderers и animations содержат Java-модели, слои и ключевые кадры. KeyframeAnimated и UnitAnimationClientboundPacket связывают состояние с воспроизведением. Текстуры и перевод берутся из assets/reignofnether. SoundRegistrar, sounds.json, SoundClientEvents и FadeableMusicInstance управляют эффектами и темами. ParticleRegistrar и particles/ содержат эффекты, включая ManaParticle и LevelUpParticle. Проверять регистрацию на клиенте, отсутствие загрузки рендера на сервере, поведение звука под туманом и [права на ресурсы](LICENSE_AUDIT.md).
