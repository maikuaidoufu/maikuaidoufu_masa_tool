package cn.maikuaidoufu.client.gui;

import cn.maikuaidoufu.MasaToolMod;
import fi.dy.masa.malilib.gui.GuiBase;
import fi.dy.masa.malilib.gui.button.ButtonGeneric;
import fi.dy.masa.malilib.util.StringUtils;
import net.fabricmc.loader.api.FabricLoader;

/**
 * Mod main menu in the style of Litematica's main menu: title at the top,
 * feature and configuration entries in two columns on the upper left, and the
 * author credit in the lower-left corner.
 */
public final class GuiMainMenu extends GuiBase
{
    public GuiMainMenu()
    {
        this.setTitle(StringUtils.translate("maikuaidoufu_masa_tool.title.main_menu", displayVersion()));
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

        String author = StringUtils.translate("maikuaidoufu_masa_tool.main_menu.author");
        this.addLabel(x, this.getScreenHeight() - 16, this.getStringWidth(author) + 4, 12, 0xFFAAAAAA, author);
    }

    /** Shows only the mod version (2.0.0 from 2.0.0+26.1.2); the suffix is the MC target. */
    private static String displayVersion()
    {
        String version = FabricLoader.getInstance().getModContainer(MasaToolMod.MOD_ID)
            .map(container -> container.getMetadata().getVersion().getFriendlyString())
            .orElse("?");
        int plus = version.indexOf('+');
        return plus >= 0 ? version.substring(0, plus) : version;
    }
}
