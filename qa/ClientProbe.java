package com.solegendary.reignofnether.qa;

import com.solegendary.reignofnether.building.production.ProductionItems;
import com.solegendary.reignofnether.research.ResearchClient;
import com.solegendary.reignofnether.unit.interfaces.Unit;
import com.solegendary.reignofnether.unit.UnitAction;
import com.solegendary.reignofnether.unit.packets.UnitActionServerboundPacket;
import com.solegendary.reignofnether.registrars.PacketHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="reignofnether", value=Dist.CLIENT)
public class ClientProbe {
    private static int t;
    private static boolean sent;
    @SubscribeEvent
    public static void observe(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || ++t % 40 != 0) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            if (mc.screen != null) System.out.println("RONQA SCREEN " + mc.screen.getClass().getSimpleName());
            if (mc.screen instanceof TitleScreen && mc.getOverlay() == null && Boolean.getBoolean("ron.menu")) {
                System.out.println("RONQA MENU");
                mc.stop();
            }
            return;
        }
        int owned = 0;
        Entity first = null;
        for (Entity e : mc.level.entitiesForRendering())
            if (e instanceof Unit u && "StageOne".equals(u.getOwnerName())) {
                first = e;
                owned++;
            }
        if (!sent && owned == 1 && ResearchClient.hasResearch(ProductionItems.RESEARCH_MILITIA_BOWS)) {
            PacketHandler.INSTANCE.sendToServer(new UnitActionServerboundPacket("StageOne", UnitAction.MOVE,
                    -1, new int[]{first.getId()}, first.blockPosition().east(8), BlockPos.ZERO, false));
            sent = true;
            System.out.println("RONQA COMMAND");
        }
        System.out.printf("RONQA CLIENT owned=%d research=%s%n", owned,
                ResearchClient.hasResearch(ProductionItems.RESEARCH_MILITIA_BOWS));
    }
}
