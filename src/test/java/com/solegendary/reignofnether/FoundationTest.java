package com.solegendary.reignofnether;

import com.solegendary.reignofnether.resources.Resources;
import com.solegendary.reignofnether.unit.UnitAction;
import com.solegendary.reignofnether.unit.packets.UnitActionServerboundPacket;
import io.netty.buffer.Unpooled;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FoundationTest {
    @Test
    void resourceAnimationConvergesToServerBalance() {
        Resources server = new Resources("Team", 150, 500, 300, 10);
        Resources hud = new Resources("Team", 150, 500, 300, 10);
        server.changeInstantly(-100, 15, -125, 3);
        hud.changeOverTime(-100, 15, -125, 3);
        for (int tick = 0; tick < 100; tick++) {
            assertEquals(server.getTotalValue(), hud.getTotalValue());
            hud.tick();
        }
        assertArrayEquals(new int[]{server.food, server.wood, server.ore, server.emerald},
                new int[]{hud.food, hud.wood, hud.ore, hud.emerald});
        assertArrayEquals(new int[4], new int[]{hud.foodToAdd, hud.woodToAdd, hud.oreToAdd, hud.emeraldToAdd});
    }

    @Test
    void formationCommandKeepsTargetsAndQueueFlags() {
        FriendlyByteBuf buffer = new FriendlyByteBuf(Unpooled.buffer());
        try {
            int[] ids = {3, 129, 4096};
            BlockPos point = new BlockPos(-17, -60, 33);
            BlockPos building = new BlockPos(45, 70, -5);
            new UnitActionServerboundPacket("Team", UnitAction.MOVE, -1, ids, point, building, true, false).encode(buffer);
            UnitActionServerboundPacket decoded = new UnitActionServerboundPacket(buffer);
            assertFalse(buffer.isReadable());
            buffer.clear();
            decoded.encode(buffer);
            assertEquals("Team", buffer.readUtf());
            assertEquals(UnitAction.MOVE, buffer.readEnum(UnitAction.class));
            assertEquals(-1, buffer.readInt());
            assertArrayEquals(ids, buffer.readVarIntArray());
            assertEquals(point, buffer.readBlockPos());
            assertEquals(building, buffer.readBlockPos());
            assertTrue(buffer.readBoolean());
            assertFalse(buffer.readBoolean());
            assertFalse(buffer.isReadable());
        } finally {
            buffer.release();
        }
    }
}
