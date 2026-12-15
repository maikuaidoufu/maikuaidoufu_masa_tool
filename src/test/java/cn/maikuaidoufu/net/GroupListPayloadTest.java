package cn.maikuaidoufu.net;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import cn.maikuaidoufu.region.RegionLimits;
import cn.maikuaidoufu.server.ServerConfig;
import io.netty.buffer.Unpooled;
import io.netty.handler.codec.DecoderException;
import java.util.List;
import net.minecraft.network.FriendlyByteBuf;
import org.junit.jupiter.api.Test;

class GroupListPayloadTest
{
    @Test
    void roundTripsAllowedFlagAndRequiredPermissionLevel()
    {
        FriendlyByteBuf buffer = new FriendlyByteBuf(Unpooled.buffer());

        try
        {
            GroupListPayload original = new GroupListPayload(
                RegionLimits.PROTOCOL_VERSION, false, 4, List.of());
            GroupListPayload.CODEC.encode(buffer, original);
            assertEquals(original, GroupListPayload.CODEC.decode(buffer));
        }
        finally
        {
            buffer.release();
        }
    }

    @Test
    void rejectsRequiredPermissionLevelOutsideZeroToFour()
    {
        FriendlyByteBuf buffer = new FriendlyByteBuf(Unpooled.buffer());

        try
        {
            buffer.writeVarInt(RegionLimits.PROTOCOL_VERSION);
            buffer.writeBoolean(false);
            buffer.writeVarInt(5);
            buffer.writeVarInt(0);
            assertThrows(DecoderException.class, () -> GroupListPayload.CODEC.decode(buffer));
        }
        finally
        {
            buffer.release();
        }
    }

    @Test
    void defaultPermissionLevelIsThreeAndRangeEndsAtFour()
    {
        assertEquals(3, ServerConfig.DEFAULT_REQUIRED_PERMISSION_LEVEL);
        assertEquals(4, ServerConfig.MAX_PERMISSION_LEVEL);
    }
}
