package cn.maikuaidoufu.server;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permission;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.server.permissions.Permissions;

/**
 * Single permission gate for every feature of the mod. The required level is
 * configured once in {@link ServerConfig}; 0 allows everyone and 1-4 map to
 * Minecraft's moderator, gamemaster, admin and owner command permissions.
 */
public final class RegionPermissions
{
    private static final Permission[] TIERS = {
        Permissions.COMMANDS_MODERATOR,
        Permissions.COMMANDS_GAMEMASTER,
        Permissions.COMMANDS_ADMIN,
        Permissions.COMMANDS_OWNER
    };

    private RegionPermissions()
    {
    }

    public static boolean canUse(ServerPlayer player)
    {
        if (player == null)
        {
            return false;
        }

        int required = ServerConfig.requiredPermissionLevel();

        if (required <= 0)
        {
            return true;
        }

        int firstTier = Math.min(required, TIERS.length) - 1;
        PermissionSet permissions = player.permissions();

        for (int tier = firstTier; tier < TIERS.length; tier++)
        {
            if (permissions.hasPermission(TIERS[tier]))
            {
                return true;
            }
        }

        return false;
    }
}
