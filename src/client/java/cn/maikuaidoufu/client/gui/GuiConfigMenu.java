package cn.maikuaidoufu.client.gui;

import fi.dy.masa.malilib.gui.GuiBase;
import fi.dy.masa.malilib.gui.button.ButtonGeneric;
import fi.dy.masa.malilib.util.StringUtils;

/**
 * Configuration menu: rendering settings and hotkeys each get their own page.
 */
public final class GuiConfigMenu extends GuiBase
{
    public GuiConfigMenu()
    {
        this.setTitle(StringUtils.translate("maikuaidoufu_masa_tool.title.config_menu"));
    }

    @Override
    public void initGui()
    {
        super.initGui();
        this.clearWidgets();
        this.clearButtons();

        int x = 12;
        ButtonGeneric back = new ButtonGeneric(x, 26, -1, 20,
            StringUtils.translate("maikuaidoufu_masa_tool.button.back"));
        this.addButton(back, (button, mouseButton) -> GuiBase.openGui(new GuiMainMenu()));

        String render = StringUtils.translate("maikuaidoufu_masa_tool.config_menu.render");
        String hotkeys = StringUtils.translate("maikuaidoufu_masa_tool.config_menu.hotkeys");
        int width = Math.max(120, Math.max(this.getStringWidth(render), this.getStringWidth(hotkeys)) + 24);
        int y = 52;

        ButtonGeneric renderButton = new ButtonGeneric(x, y, width, 20, render);
        this.addButton(renderButton, (button, mouseButton) -> GuiBase.openGui(new GuiRenderConfig()));
        y += 24;

        ButtonGeneric hotkeysButton = new ButtonGeneric(x, y, width, 20, hotkeys);
        this.addButton(hotkeysButton, (button, mouseButton) -> GuiBase.openGui(new GuiHotkeys()));
    }
}
