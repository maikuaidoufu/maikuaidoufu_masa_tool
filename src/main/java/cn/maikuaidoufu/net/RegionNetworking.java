package cn.maikuaidoufu.net;

import cn.maikuaidoufu.MasaToolMod;
import cn.maikuaidoufu.permissions.Feature;
import cn.maikuaidoufu.region.Box;
import cn.maikuaidoufu.region.RegionEntry;
import cn.maikuaidoufu.region.RegionGroup;
import cn.maikuaidoufu.region.RegionLimits;
import cn.maikuaidoufu.server.FeaturePermissions;
import cn.maikuaidoufu.server.RegionManager;
import cn.maikuaidoufu.server.RegionPermissions;
import cn.maikuaidoufu.server.RegionStore;
import cn.maikuaidoufu.server.ServerConfig;
import java.util.List;
import java.util.UUID;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;

public final class RegionNetworking
{
    private static final SnapshotRequestLimiter SNAPSHOT_REQUESTS = new SnapshotRequestLimiter();

    private RegionNetworking()
    {
    }

    public static void registerPayloads()
    {
        PayloadTypeRegistry.serverboundPlay().registerLarge(CreateGroupPayload.TYPE, CreateGroupPayload.CODEC, RegionLimits.MAX_PAYLOAD_SIZE);
        PayloadTypeRegistry.serverboundPlay().registerLarge(CreateEntryPayload.TYPE, CreateEntryPayload.CODEC, RegionLimits.MAX_PAYLOAD_SIZE);
        PayloadTypeRegistry.serverboundPlay().registerLarge(GroupControlPayload.TYPE, GroupControlPayload.CODEC, RegionLimits.MAX_PAYLOAD_SIZE);
        PayloadTypeRegistry.serverboundPlay().registerLarge(EntryControlPayload.TYPE, EntryControlPayload.CODEC, RegionLimits.MAX_PAYLOAD_SIZE);
        PayloadTypeRegistry.serverboundPlay().register(RequestSnapshotPayload.TYPE, RequestSnapshotPayload.CODEC);

        PayloadTypeRegistry.clientboundPlay().registerLarge(GroupListPayload.TYPE, GroupListPayload.CODEC, RegionLimits.MAX_SNAPSHOT_PAYLOAD_SIZE);
        PayloadTypeRegistry.clientboundPlay().registerLarge(GroupUpsertPayload.TYPE, GroupUpsertPayload.CODEC, RegionLimits.MAX_PAYLOAD_SIZE);
        PayloadTypeRegistry.clientboundPlay().register(GroupRemovePayload.TYPE, GroupRemovePayload.CODEC);
    }

    public static void registerServerHandlers()
    {
        ServerPlayNetworking.registerGlobalReceiver(CreateGroupPayload.TYPE, (payload, context) ->
            context.server().execute(() -> handleCreateGroup(context.player(), context.server(), payload))
        );
        ServerPlayNetworking.registerGlobalReceiver(CreateEntryPayload.TYPE, (payload, context) ->
            context.server().execute(() -> handleCreateEntry(context.player(), context.server(), payload))
        );
        ServerPlayNetworking.registerGlobalReceiver(GroupControlPayload.TYPE, (payload, context) ->
            context.server().execute(() -> handleGroupControl(context.player(), context.server(), payload))
        );
        ServerPlayNetworking.registerGlobalReceiver(EntryControlPayload.TYPE, (payload, context) ->
            context.server().execute(() -> handleEntryControl(context.player(), context.server(), payload))
        );
        ServerPlayNetworking.registerGlobalReceiver(RequestSnapshotPayload.TYPE, (payload, context) ->
            context.server().execute(() ->
            {
                ServerPlayer player = context.player();

                if (SNAPSHOT_REQUESTS.tryAcquire(player.getUUID(), System.nanoTime()))
                {
                    sendSnapshot(player);
                }
            })
        );
    }

    public static void onPlayerDisconnect(ServerPlayer player)
    {
        if (player != null)
        {
            SNAPSHOT_REQUESTS.remove(player.getUUID());
        }
    }

    public static void clearRateLimits()
    {
        SNAPSHOT_REQUESTS.clear();
    }

    public static void sendSnapshot(ServerPlayer player)
    {
        if (player == null || !ServerPlayNetworking.canSend(player, GroupListPayload.TYPE))
        {
            return;
        }

        // Players without VIEW_REGIONS must not learn other players' region
        // names, coordinates or owners. They still receive the snapshot so the
        // client can show the correct permission state and protocol version.
        List<RegionGroup> groups = FeaturePermissions.allows(player, Feature.VIEW_REGIONS)
            ? RegionManager.getGroups()
            : List.of();

        GroupListPayload payload = new GroupListPayload(
            RegionLimits.PROTOCOL_VERSION,
            FeaturePermissions.mask(player),
            groups
        );

        ServerPlayNetworking.send(player, payload);
    }

    public static void broadcast(MinecraftServer server)
    {
        for (ServerPlayer player : server.getPlayerList().getPlayers())
        {
            sendSnapshot(player);
        }
    }

    /**
     * Sends only the changed group to players who may see the region list.
     * This replaces the O(total entries) full broadcast after every mutation.
     */
    public static void broadcastGroupUpsert(MinecraftServer server, RegionGroup group)
    {
        for (ServerPlayer player : server.getPlayerList().getPlayers())
        {
            if (FeaturePermissions.allows(player, Feature.VIEW_REGIONS)
                && ServerPlayNetworking.canSend(player, GroupUpsertPayload.TYPE))
            {
                ServerPlayNetworking.send(player, new GroupUpsertPayload(group));
            }
        }
    }

    public static void broadcastGroupRemoved(MinecraftServer server, UUID groupId)
    {
        for (ServerPlayer player : server.getPlayerList().getPlayers())
        {
            if (FeaturePermissions.allows(player, Feature.VIEW_REGIONS)
                && ServerPlayNetworking.canSend(player, GroupRemovePayload.TYPE))
            {
                ServerPlayNetworking.send(player, new GroupRemovePayload(groupId));
            }
        }
    }

    private static void handleCreateGroup(ServerPlayer player, MinecraftServer server, CreateGroupPayload payload)
    {
        if (!FeaturePermissions.allows(player, Feature.CREATE_GROUP))
        {
            message(player, "maikuaidoufu_masa_tool.message.no_permission");
            return;
        }

        if (payload.entries().isEmpty()
            || payload.entries().size() > ServerConfig.maxEntriesPerGroup()
            || RegionManager.totalEntryCount() + payload.entries().size() > ServerConfig.maxTotalEntries())
        {
            message(player, "maikuaidoufu_masa_tool.message.entry_limit");
            return;
        }

        if (RegionManager.getGroups().size() >= ServerConfig.maxGroups())
        {
            message(player, "maikuaidoufu_masa_tool.message.group_limit");
            return;
        }

        for (EntryDraft draft : payload.entries())
        {
            if (!validDraft(server, draft))
            {
                message(player, "maikuaidoufu_masa_tool.message.invalid_region");
                return;
            }
        }

        RegionGroup group = RegionManager.createGroup(
            payload.name(),
            payload.source(),
            payload.entries(),
            player,
            System.currentTimeMillis()
        );

        boolean saved = saveOrWarn(player);
        broadcastGroupUpsert(server, group);

        if (saved)
        {
            message(player, "maikuaidoufu_masa_tool.message.group_created", group.name());
        }
    }

    private static void handleCreateEntry(ServerPlayer player, MinecraftServer server, CreateEntryPayload payload)
    {
        RegionGroup group = RegionManager.getGroup(payload.groupId());

        if (group == null)
        {
            message(player, "maikuaidoufu_masa_tool.message.group_missing");
            return;
        }

        if (!RegionPermissions.canCreateEntry(player, group))
        {
            message(player, "maikuaidoufu_masa_tool.message.no_permission");
            return;
        }

        if (group.entries().size() >= ServerConfig.maxEntriesPerGroup()
            || RegionManager.totalEntryCount() >= ServerConfig.maxTotalEntries())
        {
            message(player, "maikuaidoufu_masa_tool.message.entry_limit");
            return;
        }

        if (!validDimension(server, payload.dimension())
            || !payload.box().isValid()
            || !RegionLimits.validName(payload.name()))
        {
            message(player, "maikuaidoufu_masa_tool.message.invalid_region");
            return;
        }

        RegionGroup next = RegionManager.createEntry(
            payload.groupId(),
            payload.name(),
            payload.dimension(),
            payload.box(),
            payload.enabled(),
            player,
            System.currentTimeMillis()
        );

        if (next == null)
        {
            message(player, "maikuaidoufu_masa_tool.message.group_missing");
            return;
        }

        boolean saved = saveOrWarn(player);
        broadcastGroupUpsert(server, next);

        if (saved)
        {
            message(player, "maikuaidoufu_masa_tool.message.entry_created", payload.name());
        }
    }

    private static void handleGroupControl(ServerPlayer player, MinecraftServer server, GroupControlPayload payload)
    {
        RegionGroup group = RegionManager.getGroup(payload.groupId());

        if (group == null)
        {
            message(player, "maikuaidoufu_masa_tool.message.group_missing");
            return;
        }

        boolean permitted = switch (payload.action())
        {
            case SET_ENABLED, RENAME -> RegionPermissions.canEditGroup(player, group);
            case DELETE -> RegionPermissions.canDeleteGroup(player, group);
            case CLEAR -> RegionPermissions.canClearGroup(player, group);
        };

        if (!permitted)
        {
            message(player, "maikuaidoufu_masa_tool.message.no_permission");
            return;
        }

        long now = System.currentTimeMillis();
        RegionGroup updated = null;
        boolean removed = false;

        switch (payload.action())
        {
            case SET_ENABLED ->
            {
                updated = RegionManager.setGroupEnabled(group.id(), payload.enabled(), now);
            }
            case RENAME ->
            {
                if (!group.defaultGroup() && RegionLimits.validName(payload.name()))
                {
                    updated = RegionManager.renameGroup(group.id(), payload.name(), now);
                }
                else
                {
                    message(player, "maikuaidoufu_masa_tool.message.invalid_name");
                }
            }
            case DELETE -> removed = RegionManager.deleteGroup(group.id());
            case CLEAR ->
            {
                updated = RegionManager.clearGroup(group.id(), now);
            }
        }

        if (updated != null || removed)
        {
            boolean saved = saveOrWarn(player);

            if (removed)
            {
                broadcastGroupRemoved(server, group.id());
            }
            else
            {
                broadcastGroupUpsert(server, updated);
            }

            if (saved && removed)
            {
                message(player, "maikuaidoufu_masa_tool.message.group_deleted");
            }
        }
    }

    private static void handleEntryControl(ServerPlayer player, MinecraftServer server, EntryControlPayload payload)
    {
        RegionGroup group = RegionManager.getGroup(payload.groupId());

        if (group == null)
        {
            message(player, "maikuaidoufu_masa_tool.message.group_missing");
            return;
        }

        RegionEntry entry = group.entry(payload.entryId());

        if (entry == null)
        {
            message(player, "maikuaidoufu_masa_tool.message.entry_missing");
            return;
        }

        if (!RegionPermissions.canEditEntry(player, group, entry))
        {
            message(player, "maikuaidoufu_masa_tool.message.no_permission");
            return;
        }

        long now = System.currentTimeMillis();

        RegionGroup updated;

        if (payload.action() == EntryControlPayload.Action.SET_ENABLED)
        {
            updated = RegionManager.setEntryEnabled(group.id(), entry.id(), payload.enabled(), now);
        }
        else
        {
            updated = RegionManager.deleteEntry(group.id(), entry.id(), now);
        }

        if (updated != null)
        {
            saveOrWarn(player);
            broadcastGroupUpsert(server, updated);
        }
    }

    private static boolean saveOrWarn(ServerPlayer player)
    {
        boolean saved = RegionStore.save();

        if (!saved)
        {
            message(player, "maikuaidoufu_masa_tool.message.save_failed");
        }

        return saved;
    }

    private static boolean validDraft(MinecraftServer server, EntryDraft draft)
    {
        return draft != null
            && RegionLimits.validName(draft.name())
            && validDimension(server, draft.dimension())
            && draft.box().isValid();
    }

    private static boolean validDimension(MinecraftServer server, String dimension)
    {
        if (!RegionLimits.validDimension(dimension))
        {
            return false;
        }

        Identifier id = Identifier.tryParse(dimension);

        if (id == null)
        {
            return false;
        }

        ResourceKey<Level> key = ResourceKey.create(Registries.DIMENSION, id);
        return server.getLevel(key) != null;
    }

    private static void message(ServerPlayer player, String key, Object... args)
    {
        if (player != null)
        {
            player.sendSystemMessage(Component.translatable(key, args));
        }
    }
}
