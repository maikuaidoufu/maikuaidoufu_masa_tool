package cn.maikuaidoufu.server;

import cn.maikuaidoufu.MasaToolMod;
import cn.maikuaidoufu.region.RegionLimits;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

/**
 * Server-side settings: the single permission level required to use any mod
 * feature, plus the group/sub-region count limits.
 */
public final class ServerConfig
{
    public static final int DEFAULT_REQUIRED_PERMISSION_LEVEL = 3;
    public static final int MAX_PERMISSION_LEVEL = 4;
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String FILE_NAME = "maikuaidoufu_masa_tool-server.json";

    private static int requiredPermissionLevel = DEFAULT_REQUIRED_PERMISSION_LEVEL;
    private static int maxGroups = RegionLimits.MAX_GROUPS;
    private static int maxEntriesPerGroup = RegionLimits.MAX_ENTRIES_PER_GROUP;
    private static int maxTotalEntries = RegionLimits.MAX_TOTAL_ENTRIES;

    private ServerConfig()
    {
    }

    public static void load()
    {
        requiredPermissionLevel = DEFAULT_REQUIRED_PERMISSION_LEVEL;
        maxGroups = RegionLimits.MAX_GROUPS;
        maxEntriesPerGroup = RegionLimits.MAX_ENTRIES_PER_GROUP;
        maxTotalEntries = RegionLimits.MAX_TOTAL_ENTRIES;

        Path file = FabricLoader.getInstance().getConfigDir().resolve(FILE_NAME);

        if (!Files.exists(file))
        {
            save(file);
            return;
        }

        try
        {
            JsonObject root = JsonParser.parseString(Files.readString(file, StandardCharsets.UTF_8)).getAsJsonObject();
            boolean missingPermissionLevel = !root.has("requiredPermissionLevel");
            requiredPermissionLevel = clamp(root, "requiredPermissionLevel", requiredPermissionLevel,
                0, MAX_PERMISSION_LEVEL);
            maxGroups = clamp(root, "maxGroups", maxGroups, 1, RegionLimits.MAX_GROUPS);
            maxEntriesPerGroup = clamp(root, "maxEntriesPerGroup", maxEntriesPerGroup, 1, RegionLimits.MAX_ENTRIES_PER_GROUP);
            maxTotalEntries = clamp(root, "maxTotalEntries", maxTotalEntries, 1, RegionLimits.MAX_TOTAL_ENTRIES);
            MasaToolMod.LOGGER.info("Loaded server config from {}", file);

            if (missingPermissionLevel)
            {
                // Write the new setting into configs created by older builds.
                save(file);
            }
        }
        catch (Exception e)
        {
            MasaToolMod.LOGGER.error("Failed to load server config from {}", file, e);
        }
    }

    private static int clamp(JsonObject root, String key, int fallback, int min, int max)
    {
        if (!root.has(key))
        {
            return fallback;
        }

        int value = root.get(key).getAsInt();
        return Math.max(min, Math.min(max, value));
    }

    private static void save(Path file)
    {
        JsonObject root = new JsonObject();
        root.addProperty("requiredPermissionLevel", requiredPermissionLevel);
        root.addProperty("maxGroups", maxGroups);
        root.addProperty("maxEntriesPerGroup", maxEntriesPerGroup);
        root.addProperty("maxTotalEntries", maxTotalEntries);

        try
        {
            Files.createDirectories(file.getParent());
            Files.writeString(file, GSON.toJson(root), StandardCharsets.UTF_8);
        }
        catch (IOException e)
        {
            MasaToolMod.LOGGER.error("Failed to save server config to {}", file, e);
        }
    }

    public static int maxGroups()
    {
        return maxGroups;
    }

    /**
     * Minimum Minecraft command permission level (0-4) required to use any
     * feature of this mod. 0 allows everyone; 1-4 map to moderator, gamemaster,
     * admin and owner respectively.
     */
    public static int requiredPermissionLevel()
    {
        return requiredPermissionLevel;
    }

    public static int maxEntriesPerGroup()
    {
        return maxEntriesPerGroup;
    }

    public static int maxTotalEntries()
    {
        return maxTotalEntries;
    }
}
