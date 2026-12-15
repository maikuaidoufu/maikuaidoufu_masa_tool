package cn.maikuaidoufu.client;

import cn.maikuaidoufu.net.GroupListPayload;
import cn.maikuaidoufu.region.RegionEntry;
import cn.maikuaidoufu.region.RegionGroup;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Client mirror of the region list and whether the server currently grants
 * access. These checks only drive the GUI; the server re-validates every
 * action.
 */
public final class ClientGroupStore
{
    private static volatile List<RegionGroup> groups = List.of();
    private static volatile boolean connected;
    private static volatile boolean allowed;
    private static volatile int requiredPermissionLevel = 4;
    private static volatile int protocolVersion = -1;

    private ClientGroupStore()
    {
    }

    public static void apply(GroupListPayload payload)
    {
        protocolVersion = payload.protocolVersion();
        allowed = payload.allowed();
        requiredPermissionLevel = payload.requiredPermissionLevel();
        groups = payload.groups();
        connected = true;
    }

    public static void clear()
    {
        groups = List.of();
        connected = false;
        allowed = false;
        requiredPermissionLevel = 4;
        protocolVersion = -1;
    }

    /**
     * Applies an incremental update received after the initial snapshot.
     * Before the first snapshot the update is ignored; the pending snapshot
     * request will contain the current state instead.
     */
    public static boolean upsertGroup(RegionGroup group)
    {
        if (!connected || group == null)
        {
            return false;
        }

        List<RegionGroup> next = new ArrayList<>(groups);

        for (int i = 0; i < next.size(); i++)
        {
            if (next.get(i).id().equals(group.id()))
            {
                if (next.get(i).equals(group))
                {
                    return false;
                }

                next.set(i, group);
                groups = List.copyOf(next);
                return true;
            }
        }

        next.add(group);
        groups = List.copyOf(next);
        return true;
    }

    public static boolean removeGroup(UUID groupId)
    {
        if (!connected || groupId == null)
        {
            return false;
        }

        List<RegionGroup> next = new ArrayList<>(groups.size());

        for (RegionGroup group : groups)
        {
            if (!group.id().equals(groupId))
            {
                next.add(group);
            }
        }

        if (next.size() == groups.size())
        {
            return false;
        }

        groups = List.copyOf(next);
        return true;
    }

    public static boolean isConnected()
    {
        return connected;
    }

    /** Whether the server currently grants this player access to mod features. */
    public static boolean isAllowed()
    {
        return connected && allowed;
    }

    /** The single minimum permission level configured on the server. */
    public static int requiredPermissionLevel()
    {
        return requiredPermissionLevel;
    }

    public static int protocolVersion()
    {
        return protocolVersion;
    }

    public static List<RegionGroup> groups()
    {
        return groups;
    }

    public static RegionGroup group(UUID groupId)
    {
        for (RegionGroup group : groups)
        {
            if (group.id().equals(groupId))
            {
                return group;
            }
        }

        return null;
    }

    public static boolean canCreate()
    {
        return isAllowed();
    }

    public static boolean canEditGroup(RegionGroup group)
    {
        return isAllowed() && group != null;
    }

    public static boolean canCreateEntry(RegionGroup group)
    {
        return isAllowed() && group != null;
    }

    public static boolean canEditEntry(RegionGroup group, RegionEntry entry)
    {
        return isAllowed() && group != null && entry != null;
    }

    public static boolean canDeleteGroup(RegionGroup group)
    {
        return isAllowed() && group != null && !group.defaultGroup();
    }

    public static boolean canClearGroup(RegionGroup group)
    {
        return isAllowed() && group != null;
    }
}
