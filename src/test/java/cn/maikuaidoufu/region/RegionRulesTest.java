package cn.maikuaidoufu.region;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import org.junit.jupiter.api.Test;

class RegionRulesTest
{
    @Test
    void boxNormalizesCornersAndIsInclusive()
    {
        Box box = new Box(10, 20, 30, -5, -10, 0);
        assertEquals(-5, box.minX());
        assertEquals(-10, box.minY());
        assertEquals(0, box.minZ());
        assertEquals(10, box.maxX());
        assertEquals(20, box.maxY());
        assertEquals(30, box.maxZ());
        assertTrue(box.contains(new BlockPos(-5, -10, 0)));
        assertTrue(box.contains(new BlockPos(10, 20, 30)));
        assertTrue(box.contains(BlockPos.ZERO));
        assertFalse(box.contains(new BlockPos(-6, 0, 0)));
        assertFalse(box.contains(new BlockPos(0, 21, 0)));
        assertFalse(box.contains(new BlockPos(0, 0, 31)));
        assertEquals(16, box.sizeX());
        assertEquals(31, box.sizeY());
        assertEquals(31, box.sizeZ());
    }

    @Test
    void boxValidityStaysInsideCoordinateLimit()
    {
        int limit = RegionLimits.MAX_COORDINATE;
        assertTrue(new Box(-limit, 0, 0, limit, 0, 0).isValid());
        assertFalse(new Box(-limit - 1, 0, 0, 0, 0, 0).isValid());
        assertFalse(new Box(0, 0, 0, 0, 0, limit + 1).isValid());
    }

    @Test
    void groupEffectivenessRequiresBothGroupAndEntryEnabled()
    {
        UUID id = UUID.randomUUID();
        RegionEntry enabled = entry(id, true);
        RegionEntry disabled = entry(id, false);
        RegionGroup active = new RegionGroup(id, " g ", false, true, "src", null, "", 1L, 1L, List.of(enabled, disabled));

        assertEquals(2, active.entries().size());
        assertEquals(1, active.enabledEntryCount());
        assertEquals(1, active.effectiveEntryCount());
        assertEquals("g", active.name());
        assertEquals(0, active.withEnabled(false, 2L).effectiveEntryCount());
        assertEquals(0, active.withEntry(enabled.withEnabled(false), 2L).effectiveEntryCount());
        assertEquals(2, active.withEntry(disabled.withEnabled(true), 2L).effectiveEntryCount());
        assertEquals(1, active.withoutEntry(enabled.id(), 2L).entries().size());
    }

    private static RegionEntry entry(UUID owner, boolean enabled)
    {
        return new RegionEntry(UUID.randomUUID(), " e ", "minecraft:overworld", new Box(0, 0, 0, 1, 1, 1),
            enabled, owner, "owner", 1L);
    }
}
