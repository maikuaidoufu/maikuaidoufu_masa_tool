package cn.maikuaidoufu.net;

import cn.maikuaidoufu.MasaToolMod;
import cn.maikuaidoufu.region.RegionGroup;
import java.util.Objects;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/**
 * Incremental update: one group was created or changed. Receivers replace the
 * group with the same id, or append it when it is new.
 */
public record GroupUpsertPayload(RegionGroup group) implements CustomPacketPayload
{
    public static final CustomPacketPayload.Type<GroupUpsertPayload> TYPE =
        new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(MasaToolMod.MOD_ID, "group_upsert"));

    public static final StreamCodec<FriendlyByteBuf, GroupUpsertPayload> CODEC =
        StreamCodec.of(GroupUpsertPayload::write, GroupUpsertPayload::read);

    public GroupUpsertPayload
    {
        Objects.requireNonNull(group, "group");
    }

    private static void write(FriendlyByteBuf buf, GroupUpsertPayload payload)
    {
        RegionCodec.writeGroup(buf, payload.group);
    }

    private static GroupUpsertPayload read(FriendlyByteBuf buf)
    {
        return new GroupUpsertPayload(RegionCodec.readGroup(buf));
    }

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type()
    {
        return TYPE;
    }
}
