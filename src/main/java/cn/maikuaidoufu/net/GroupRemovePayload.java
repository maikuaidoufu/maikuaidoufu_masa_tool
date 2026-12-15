package cn.maikuaidoufu.net;

import cn.maikuaidoufu.MasaToolMod;
import java.util.Objects;
import java.util.UUID;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/**
 * Incremental update: the group with this id was deleted.
 */
public record GroupRemovePayload(UUID groupId) implements CustomPacketPayload
{
    public static final CustomPacketPayload.Type<GroupRemovePayload> TYPE =
        new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(MasaToolMod.MOD_ID, "group_remove"));

    public static final StreamCodec<FriendlyByteBuf, GroupRemovePayload> CODEC =
        StreamCodec.of(GroupRemovePayload::write, GroupRemovePayload::read);

    public GroupRemovePayload
    {
        Objects.requireNonNull(groupId, "groupId");
    }

    private static void write(FriendlyByteBuf buf, GroupRemovePayload payload)
    {
        RegionCodec.writeUuid(buf, payload.groupId);
    }

    private static GroupRemovePayload read(FriendlyByteBuf buf)
    {
        return new GroupRemovePayload(RegionCodec.readUuid(buf));
    }

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type()
    {
        return TYPE;
    }
}
