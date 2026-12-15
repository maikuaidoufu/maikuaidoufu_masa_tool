package cn.maikuaidoufu.client.gui;

import cn.maikuaidoufu.MasaToolMod;
import fi.dy.masa.malilib.gui.GuiBase;
import fi.dy.masa.malilib.gui.button.ButtonGeneric;
import fi.dy.masa.malilib.util.StringUtils;
import net.fabricmc.loader.api.FabricLoader;

/**
 * Mod main menu in the style of Litematica's main menu: title at the top,
 * feature and configuration entries in two columns on the upper left, then
 * version and author information below the configuration entry.
 */
public final class GuiMainMenu extends GuiBase
{
    public GuiMainMenu()
    {
        this.setTitle(StringUtils.translate("maikuaidoufu_masa_tool.title.main_menu", version()));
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

        ButtonGeneric regionsButton = new ButtonGeneric(x, y, -1, 20, regions, ModButtonIcons.REGION_SUPPRESSION);
        this.addButton(regionsButton, (button, mouseButton) -> GuiBase.openGui(new GuiGroupList(this)));

        int configX = regionsButton.getX() + regionsButton.getWidth() + 14;
        ButtonGeneric configButton = new ButtonGeneric(configX, y, -1, 20, config, ModButtonIcons.CONFIGURATION);
        this.addButton(configButton, (button, mouseButton) -> GuiBase.openGui(new GuiConfigMenu(this)));

        int infoY = y + 20 + 8;
        String author = StringUtils.translate("maikuaidoufu_masa_tool.main_menu.author");
        int infoWidth = Math.max(configButton.getWidth(), this.getStringWidth(author) + 4);
        this.addLabel(configX + 2, infoY, infoWidth, 12, 0xFFAAAAAA,
            StringUtils.translate("maikuaidoufu_masa_tool.general.version", version()));
        this.addLabel(configX + 2, infoY + 14, infoWidth, 12, 0xFFAAAAAA, author);
    }

    private static String version()
    {
        return FabricLoader.getInstance().getModContainer(MasaToolMod.MOD_ID)
            .map(container -> container.getMetadata().getVersion().getFriendlyString())
            .orElse("?");
    }
}
