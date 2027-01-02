package com.solegendary.reignofnether.qa;

import com.solegendary.reignofnether.building.*;
import com.solegendary.reignofnether.building.production.ProductionItems;
import com.solegendary.reignofnether.building.buildings.placements.ProductionPlacement;
import com.solegendary.reignofnether.registrars.EntityRegistrar;
import com.solegendary.reignofnether.research.ResearchServerEvents;
import com.solegendary.reignofnether.resources.ResourcesServerEvents;
import com.solegendary.reignofnether.unit.interfaces.WorkerUnit;
import com.solegendary.reignofnether.unit.*;
import com.solegendary.reignofnether.unit.interfaces.Unit;
import com.solegendary.reignofnether.unit.pathfinding.PathfinderWorkerPool;
import com.solegendary.reignofnether.unit.units.villagers.VillagerUnit;
import io.netty.buffer.ByteBuf;
import io.netty.channel.*;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ClientboundCustomPayloadPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

@Mod.EventBusSubscriber(modid="reignofnether", value=Dist.DEDICATED_SERVER)
public class ServerProbe {
    private static final String MODE = System.getProperty("ron.qa", "");
    private static final String OWNER = "StageOne";
    private static int t, y;
    private static final AtomicLong bytes = new AtomicLong(), messages = new AtomicLong();
    private static final List<LivingEntity> army = new ArrayList<>();
    private static final int[] sizes = {50,100,200,500};
    private static final List<BuildingPlacement> bases = new ArrayList<>();
    private static final List<LivingEntity> workers = new ArrayList<>();
    private static LivingEntity target, scout;
    private static ProductionPlacement shrine;
    private static int researchStart;
    private static long start, moved, depth, peak, maxQueue, firstBytes, firstMessages;
    private static final double[] positions = new double[500];

    private static void log(String format, Object... args) {
        System.out.printf(Locale.ROOT, "RONQA " + format + "%n", args);
    }

    private static <T extends LivingEntity> T spawn(ServerLevel level, EntityType<T> type, int x, int z, String owner) {
        T e = Objects.requireNonNull(type.create(level));
        e.moveTo(x + .5, y, z + .5, 0, 0);
        ((Unit)e).setOwnerName(owner);
        if (!level.addFreshEntity(e)) throw new IllegalStateException("spawn failed");
        return e;
    }

    private static void watch(ServerPlayer player) {
        ChannelPipeline pipe = player.connection.connection.channel().pipeline();
        pipe.addFirst("qa-wire", new ChannelOutboundHandlerAdapter() {
            @Override public void write(ChannelHandlerContext ctx, Object msg, ChannelPromise promise) {
                if (msg instanceof ByteBuf b) bytes.addAndGet(b.readableBytes());
                ctx.write(msg, promise);
            }
        });
        pipe.addBefore("packet_handler", "qa-mod", new ChannelOutboundHandlerAdapter() {
            @Override public void write(ChannelHandlerContext ctx, Object msg, ChannelPromise promise) {
                if (msg instanceof ClientboundCustomPayloadPacket p &&
                    p.getIdentifier().toString().equals("reignofnether:main")) messages.incrementAndGet();
                ctx.write(msg, promise);
            }
        });
    }

    @SubscribeEvent
    public static void onTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || MODE.isEmpty()) return;
        MinecraftServer server = event.getServer();
        ServerLevel level = server.overworld();
        ServerPlayer player = server.getPlayerList().getPlayerByName(OWNER);
        if (MODE.equals("network") && player == null) {
            if (t > 0) throw new IllegalStateException("QA client disconnected");
            return;
        }
        t++;
        if (t == 1) {
            y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, 0, 0);
            log("START mode=%s y=%d", MODE, y);
            if (player != null) {
                watch(player);
                player.teleportTo(.5, y + 3, .5);
            }
            if (!MODE.equals("reload")) {
                for (String command : List.of("gamerule doMobSpawning false", "gamerule doDaylightCycle false",
                        "time set midnight", "gamerule rtsPathfinding true", "forceload add -64 -64 63 63"))
                    server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), command);
            }
        }
        if (MODE.equals("reload")) {
            if (t == 100) {
                log("PAID restored=%s wood=%d", paid(), stock("Lab"));
                log("STOCK %d %d %d", stock("Team0"), stock("Team1"), stock("Team2"));
                log("RELOAD bases=%d research=%s workers=%d", BuildingServerEvents.getBuildings().stream()
                        .filter(b -> b.isBuilt && b.ownerName.startsWith("Team")).count(),
                        ResearchServerEvents.playerHasResearch(OWNER, ProductionItems.RESEARCH_MILITIA_BOWS),
                        UnitServerEvents.getAllUnits().stream().filter(e -> ((Unit)e).getOwnerName().startsWith("Team")).count());
                server.halt(false);
            }
        } else if (MODE.equals("systems")) {
            systems(server, level);
        } else {
            if (t == 40) ResearchServerEvents.addResearch(OWNER, ProductionItems.RESEARCH_MILITIA_BOWS);
            if (t == 60) scout = spawn(level, EntityRegistrar.VINDICATOR_UNIT.get(), 0, -6, OWNER);
            if (t == 300) {
                log("MOVE verified=%s", scout.getX() > 5);
                scout.discard();
            }
            if (t >= 320) load(server, level, t - 320);
        }
    }

    private static boolean paid() {
        return ResearchServerEvents.playerHasResearch("Lab", ProductionItems.RESEARCH_FIRE_RESISTANCE);
    }

    private static int stock(String owner) {
        return ResourcesServerEvents.resourcesList.stream().filter(r -> owner.equals(r.ownerName))
                .mapToInt(r -> r.wood).findFirst().orElse(-1);
    }

    private static void systems(MinecraftServer server, ServerLevel level) {
        if (t == 80) {
            Building[] buildings = {Buildings.TOWN_CENTRE, Buildings.MAUSOLEUM, Buildings.CENTRAL_PORTAL};
            List<EntityType<? extends LivingEntity>> types = List.of(EntityRegistrar.VILLAGER_UNIT.get(), EntityRegistrar.ZOMBIE_VILLAGER_UNIT.get(),
                    EntityRegistrar.GRUNT_UNIT.get());
            for (int i = 0; i < 3; i++) {
                int x = i * 36 - 36;
                String owner = "Team" + i;
                ResourcesServerEvents.assignResources(owner);
                bases.add(Objects.requireNonNull(BuildingServerEvents.placeBuilding(buildings[i],
                        new BlockPos(x, y - 1, 10), Rotation.NONE, owner, new int[0], false, false, true, true)));
                bases.get(i).selfBuilding = true;
                LivingEntity worker = spawn(level, types.get(i), x, 0, owner);
                workers.add(worker);
                BlockPos log = new BlockPos(x, y, -2);
                level.setBlockAndUpdate(log, Blocks.OAK_LOG.defaultBlockState());
                new UnitActionItem(owner, UnitAction.MOVE, -1, new int[]{worker.getId()}, log, BlockPos.ZERO).action(level);
            }
            ResearchServerEvents.addResearch(OWNER, ProductionItems.RESEARCH_MILITIA_BOWS);
            ResourcesServerEvents.assignResources("Lab");
            shrine = (ProductionPlacement) Objects.requireNonNull(BuildingServerEvents.placeBuilding(
                    Buildings.WITHER_SHRINE, new BlockPos(-28, y - 1, -32), Rotation.NONE,
                    "Lab", new int[0], false, false, true, true));
            shrine.selfBuilding = true;
            VillagerUnit citizen = spawn(level, EntityRegistrar.VILLAGER_UNIT.get(), 15, -20, OWNER);
            citizen.convertToMilitia();
            log("CONVERT owner=%s", UnitServerEvents.getAllUnits().stream().anyMatch(e ->
                    e.getType() == EntityRegistrar.TEMPORARY_MILITIA_UNIT.get() && OWNER.equals(((Unit)e).getOwnerName())));
            LivingEntity attacker = spawn(level, EntityRegistrar.VINDICATOR_UNIT.get(), 0, -35, "Left");
            target = spawn(level, EntityRegistrar.HUSK_UNIT.get(), 2, -35, "Right");
            new UnitActionItem("Left", UnitAction.ATTACK, target.getId(), new int[]{attacker.getId()}).action(level);
        }
        if (shrine != null && shrine.isBuilt && researchStart == 0) {
            researchStart = t;
            boolean started = shrine.startProductionItem(ProductionItems.RESEARCH_FIRE_RESISTANCE);
            boolean duplicate = shrine.startProductionItem(ProductionItems.RESEARCH_FIRE_RESISTANCE);
            log("QUEUE start=%s duplicate=%s tick=%d", started, duplicate, t);
        }
        if (t == 700) {
            for (LivingEntity worker : workers)
                new UnitActionItem(((Unit)worker).getOwnerName(), UnitAction.RETURN_RESOURCES_TO_CLOSEST, -1,
                        new int[]{worker.getId()}).action(level);
        }
        if (t >= 100 && t % 100 == 0) {
            for (int i = 0; i < 3; i++)
                log("SYSTEM tick=%d team=%d blocks=%d total=%d built=%s woodGone=%s cargo=%d wood=%d left=%d", t, i,
                        bases.get(i).getBlocksPlaced(), bases.get(i).getBlocksTotal(), bases.get(i).isBuilt,
                        level.getBlockState(new BlockPos(i*36-36, y, -2)).isAir(), ((Unit)workers.get(i)).getItems().size(),
                        stock("Team" + i), ((WorkerUnit)workers.get(i)).getGatherResourceGoal().getGatherTicksLeft());
            log("COMBAT hp=%.1f max=%.1f research=%s", target.getHealth(), target.getMaxHealth(),
                    ResearchServerEvents.playerHasResearch(OWNER, ProductionItems.RESEARCH_MILITIA_BOWS));
            if ((t >= 1000 && paid() && bases.stream().allMatch(b -> b.isBuilt)) || t == 2400) {
                log("PAID complete=%s wood=%d", paid(), stock("Lab"));
                server.saveEverything(false, true, true);
                server.halt(false);
            }
        }
    }

    private static void load(MinecraftServer server, ServerLevel level, int tick) {
        int stage = tick / 320, dt = tick % 320;
        if (stage == sizes.length) {
            log("END");
            server.halt(false);
            return;
        }
        int count = sizes[stage];
        if (dt == 0) {
            while (army.size() < count) {
                int i = army.size();
                army.add(spawn(level, EntityRegistrar.VINDICATOR_UNIT.get(), i%25-12, i/25-10, OWNER));
            }
        }
        if (dt == 119) {
            start = System.nanoTime();
            firstBytes = bytes.get();
            firstMessages = messages.get();
            moved = depth = peak = maxQueue = 0;
            for (int i=0; i<count; i++) positions[i] = army.get(i).getX();
        }
        if (dt >= 119 && (dt-119)%50 == 0 && dt < 319) {
            int dx = (dt-119)%100 == 0 ? 24 : -24;
            for (int i=0; i<count; i++)
                ((Unit)army.get(i)).setMoveTarget(new BlockPos(i%25-12+dx, y, i/25-10));
        }
        if (dt < 120) return;
        int queue = PathfinderWorkerPool.queueDepth();
        depth += queue;
        maxQueue = Math.max(queue, maxQueue);
        Runtime rt = Runtime.getRuntime();
        peak = Math.max(peak, rt.totalMemory()-rt.freeMemory());
        for (int i=0; i<count; i++) {
            double x = army.get(i).getX();
            if (Math.abs(x-positions[i]) > .001) moved++;
            positions[i] = x;
        }
        if (dt == 219 || dt == 319) {
            double sec = (System.nanoTime()-start)/1e9;
            long[] times = server.tickTimes.clone();
            Arrays.sort(times);
            log("SAMPLE n=%d live=%d ticks=%d seconds=%.3f mspt100=%.3f p95ms100=%.3f peakMiB=%d queueAvg=%.2f queueMax=%d movingAvg=%.1f bytes=%d packets=%d astar=%s",
                    count, army.stream().filter(Entity::isAlive).count(), dt-119, sec,
                    Arrays.stream(times).average().orElseThrow()/1e6, times[94]/1e6, peak/1048576,
                    depth/(double)(dt-119), maxQueue, moved/(double)(dt-119), bytes.get()-firstBytes,
                    messages.get()-firstMessages, UnitServerEvents.rtsPathfinding);
        }
    }
}
