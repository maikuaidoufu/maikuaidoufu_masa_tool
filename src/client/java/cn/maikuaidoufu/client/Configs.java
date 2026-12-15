package cn.maikuaidoufu.client;

import cn.maikuaidoufu.MasaToolMod;
import cn.maikuaidoufu.client.gui.GuiGroupList;
import cn.maikuaidoufu.client.gui.GuiMainMenu;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import fi.dy.masa.malilib.config.ConfigManager;
import fi.dy.masa.malilib.config.ConfigUtils;
import fi.dy.masa.malilib.config.IConfigBase;
import fi.dy.masa.malilib.config.IConfigHandler;
import fi.dy.masa.malilib.config.options.ConfigBoolean;
import fi.dy.masa.malilib.config.options.ConfigHotkey;
import fi.dy.masa.malilib.config.options.ConfigInteger;
import fi.dy.masa.malilib.event.InputEventHandler;
import fi.dy.masa.malilib.hotkeys.IHotkeyCallback;
import fi.dy.masa.malilib.hotkeys.IKeybindManager;
import fi.dy.masa.malilib.hotkeys.IKeybindProvider;
import fi.dy.masa.malilib.hotkeys.KeyAction;
import fi.dy.masa.malilib.gui.GuiBase;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.function.Supplier;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class Configs implements IConfigHandler
{
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String FILE_NAME = MasaToolMod.MOD_ID + ".json";

    public static final ConfigHotkey OPEN_GUI = new ConfigHotkey(
        "openGui",
        "C,F",
        "",
        "maikuaidoufu_masa_tool.config.name.open_gui",
        "maikuaidoufu_masa_tool.config.name.open_gui");
    public static final ConfigHotkey OPEN_REGIONS = new ConfigHotkey(
        "openRegions",
        "",
        "",
        "maikuaidoufu_masa_tool.config.name.open_regions",
        "maikuaidoufu_masa_tool.config.name.open_regions");
    /** Last selected tab in the config menu: 0 = Rendering, 1 = Hotkeys. */
    public static final ConfigInteger CONFIG_MENU_TAB = new ConfigInteger(
        "configMenuTab",
        0,
        0,
        1);
    public static final ConfigBoolean XRAY_HIGHLIGHTS = new ConfigBoolean(
        "xrayHighlights",
        false,
        "maikuaidoufu_masa_tool.config.comment.xray_render",
        "maikuaidoufu_masa_tool.config.name.xray_render",
        "maikuaidoufu_masa_tool.config.name.xray_render");
    public static final List<IConfigBase> OPTIONS =
        List.of(XRAY_HIGHLIGHTS, CONFIG_MENU_TAB);

    private Configs()
    {
    }

    public static void init()
    {
        Configs handler = new Configs();
        ConfigManager.getInstance().registerConfigHandler(MasaToolMod.MOD_ID, handler);
        handler.load();

        OPEN_GUI.getKeybind().setCallback((IHotkeyCallback) (action, keybind) ->
            handleOpenHotkey(action, GuiMainMenu::new));
        OPEN_REGIONS.getKeybind().setCallback((IHotkeyCallback) (action, keybind) ->
            handleOpenHotkey(action, () -> new GuiGroupList(new GuiMainMenu())));

        InputEventHandler.getKeybindManager().registerKeybindProvider(new IKeybindProvider()
        {
            @Override
            public void addKeysToMap(IKeybindManager manager)
            {
                manager.addKeybindToMap(OPEN_GUI.getKeybind());
                manager.addKeybindToMap(OPEN_REGIONS.getKeybind());
            }

            @Override
            public void addHotkeys(IKeybindManager manager)
            {
                manager.addHotkeysForCategory("Doufu's Masa Tool", "main", List.of(OPEN_GUI, OPEN_REGIONS));
            }
        });
    }

    private static boolean handleOpenHotkey(KeyAction action, Supplier<Screen> screenFactory)
    {
        if (action != KeyAction.PRESS)
        {
            return false;
        }

        Minecraft mc = Minecraft.getInstance();

        if (mc.screen != null)
        {
            return true;
        }

        if (!ClientGroupStore.isAllowed())
        {
            if (mc.player != null)
            {
                mc.player.displayClientMessage(
                    Component.translatable("maikuaidoufu_masa_tool.message.permission_required",
                        ClientGroupStore.requiredPermissionLevel()),
                    false);
            }

            return true;
        }

        GuiBase.openGui(screenFactory.get());
        return true;
    }

    @Override
    public void load()
    {
        Path file = FabricLoader.getInstance().getConfigDir().resolve(FILE_NAME);

        if (!Files.exists(file))
        {
            return;
        }

        try
        {
            JsonObject root = JsonParser.parseString(Files.readString(file, StandardCharsets.UTF_8)).getAsJsonObject();
            ConfigUtils.readConfigBase(root, "generic", OPTIONS);
            ConfigUtils.readHotkeys(root, "hotkeys", List.of(OPEN_GUI, OPEN_REGIONS));
        }
        catch (Exception e)
        {
            MasaToolMod.LOGGER.warn("Failed to load client config: {}", e.getMessage());
        }
    }

    public static void saveConfig()
    {
        new Configs().save();
    }

    @Override
    public void save()
    {
        Path file = FabricLoader.getInstance().getConfigDir().resolve(FILE_NAME);
        JsonObject root = new JsonObject();
        ConfigUtils.writeConfigBase(root, "generic", OPTIONS);
        ConfigUtils.writeHotkeys(root, "hotkeys", List.of(OPEN_GUI, OPEN_REGIONS));

        try
        {
            Files.createDirectories(file.getParent());
            Files.writeString(file, GSON.toJson(root), StandardCharsets.UTF_8);
        }
        catch (IOException e)
        {
            MasaToolMod.LOGGER.warn("Failed to save client config: {}", e.getMessage());
        }
    }
}
