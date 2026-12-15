package cn.maikuaidoufu.net;

import static org.junit.jupiter.api.Assertions.assertTrue;

import cn.maikuaidoufu.region.Box;
import cn.maikuaidoufu.region.RegionEntry;
import cn.maikuaidoufu.region.RegionGroup;
import cn.maikuaidoufu.region.RegionLimits;
import io.netty.buffer.Unpooled;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.network.FriendlyByteBuf;
import org.junit.jupiter.api.Test;

/**
 * Guards the advertised limits against the registered packet allowance using
 * the real wire codec and worst-case multi-byte strings.
 */
class RegionPayloadSizeTest
{
    @Test
    void worstCaseFullSnapshotFitsAndSingleGroupFitsOrdinaryPayloadLimit()
    {
        int groupsCount = RegionLimits.MAX_GROUPS;
        int entriesPerGroup = RegionLimits.MAX_TOTAL_ENTRIES / groupsCount;
        List<RegionGroup> groups = new ArrayList<>();

        for (int i = 0; i < groupsCount; i++)
        {
            groups.add(worstCaseGroup(new UUID(1L, i), entriesPerGroup));
        }

        int snapshotBytes = encodedSize(GroupListPayload.CODEC,
            new GroupListPayload(RegionLimits.PROTOCOL_VERSION, Integer.MAX_VALUE, groups));

        System.out.println("Worst-case snapshot bytes: " + snapshotBytes);
        assertTrue(snapshotBytes > RegionLimits.MAX_PAYLOAD_SIZE,
            "fixture should exceed the old 2 MiB allowance");
        assertTrue(snapshotBytes <= RegionLimits.MAX_SNAPSHOT_PAYLOAD_SIZE,
            "worst-case snapshot " + snapshotBytes + " exceeds " + RegionLimits.MAX_SNAPSHOT_PAYLOAD_SIZE);

        int upsertBytes = encodedSize(GroupUpsertPayload.CODEC,
            new GroupUpsertPayload(worstCaseGroup(UUID.randomUUID(), RegionLimits.MAX_ENTRIES_PER_GROUP)));

        System.out.println("Worst-case group upsert bytes: " + upsertBytes);
        assertTrue(upsertBytes <= RegionLimits.MAX_PAYLOAD_SIZE,
            "worst-case group upsert " + upsertBytes + " exceeds " + RegionLimits.MAX_PAYLOAD_SIZE);
    }

    private static RegionGroup worstCaseGroup(UUID id, int entriesCount)
    {
        UUID owner = UUID.randomUUID();
        List<RegionEntry> entries = new ArrayList<>(entriesCount);

        for (int i = 0; i < entriesCount; i++)
        {
            entries.add(new RegionEntry(
                UUID.randomUUID(),
                "域".repeat(RegionLimits.MAX_NAME_LENGTH),
                "维".repeat(RegionLimits.MAX_DIMENSION_LENGTH),
                new Box(-30_000_000, -64, -30_000_000, 30_000_000, 320, 30_000_000),
                true,
                owner,
                "主".repeat(RegionLimits.MAX_NAME_LENGTH),
                Long.MAX_VALUE));
        }

        return new RegionGroup(
            id,
            "区".repeat(RegionLimits.MAX_NAME_LENGTH),
            false,
            true,
            "源".repeat(RegionLimits.MAX_SOURCE_LENGTH),
            owner,
            "主".repeat(RegionLimits.MAX_NAME_LENGTH),
            Long.MAX_VALUE,
            Long.MAX_VALUE,
            entries);
    }

    private static <T> int encodedSize(net.minecraft.network.codec.StreamCodec<FriendlyByteBuf, T> codec, T value)
    {
        FriendlyByteBuf buffer = new FriendlyByteBuf(Unpooled.buffer());

        try
        {
            codec.encode(buffer, value);
            return buffer.readableBytes();
        }
        finally
        {
            buffer.release();
        }
    }
}
