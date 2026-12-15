package cn.maikuaidoufu.client.gui;

import cn.maikuaidoufu.MasaToolMod;
import fi.dy.masa.malilib.gui.GuiBase;
import fi.dy.masa.malilib.gui.button.ButtonGeneric;
import fi.dy.masa.malilib.util.StringUtils;
import net.fabricmc.loader.api.FabricLoader;

/**
 * Mod main menu in the style of Litematica's main menu: title at the top,
 * feature and configuration entries stacked on the upper left, then version
 * and author information below the configuration entry.
 */
public final class GuiMainMenu extends GuiBase
{
    public GuiMainMenu()
    {
        this.setTitle(StringUtils.translate("maikuaidoufu_masa_tool.title.main_menu"));
    }

    @Override
    public void initGui()
    {
        super.initGui();
        this.clearWidgets();
        this.clearButtons();

        int x = 12;
        int y = 34;
        String regions = StringUtils.translate("maikuaidoufu_masa_tool.main_menu.regions");
        String config = StringUtils.translate("maikuaidoufu_masa_tool.main_menu.config");
        int buttonWidth = Math.max(120, Math.max(this.getStringWidth(regions), this.getStringWidth(config)) + 24);

        ButtonGeneric regionsButton = new ButtonGeneric(x, y, buttonWidth, 20, regions);
        this.addButton(regionsButton, (button, mouseButton) -> GuiBase.openGui(new GuiGroupList()));
        y += 24;

        ButtonGeneric configButton = new ButtonGeneric(x, y, buttonWidth, 20, config);
        this.addButton(configButton, (button, mouseButton) -> GuiBase.openGui(new GuiConfigMenu()));

        int infoY = y + 20 + 8;
        int infoWidth = Math.max(buttonWidth, 260);
        this.addLabel(x + 2, infoY, infoWidth, 12, 0xFFAAAAAA,
            StringUtils.translate("maikuaidoufu_masa_tool.general.version", version()));
        this.addLabel(x + 2, infoY + 14, infoWidth, 12, 0xFFAAAAAA,
            StringUtils.translate("maikuaidoufu_masa_tool.main_menu.author"));
    }

    private static String version()
    {
        return FabricLoader.getInstance().getModContainer(MasaToolMod.MOD_ID)
            .map(container -> container.getMetadata().getVersion().getFriendlyString())
            .orElse("?");
    }
}
