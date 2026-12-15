package cn.maikuaidoufu.client.gui;

import cn.maikuaidoufu.client.Configs;
import fi.dy.masa.malilib.gui.GuiBase;
import fi.dy.masa.malilib.gui.button.ButtonGeneric;
import fi.dy.masa.malilib.util.StringUtils;

/**
 * Rendering settings opened from the configuration menu.
 */
public final class GuiRenderConfig extends GuiBase
{
    public GuiRenderConfig()
    {
        this.setTitle(StringUtils.translate("maikuaidoufu_masa_tool.title.render"));
    }

    @Override
    public void initGui()
    {
        super.initGui();
        this.clearWidgets();
        this.clearButtons();

        ButtonGeneric back = new ButtonGeneric(12, 26, -1, 20,
            StringUtils.translate("maikuaidoufu_masa_tool.button.back"));
        this.addButton(back, (button, mouseButton) -> GuiBase.openGui(new GuiConfigMenu()));

        HintOnOff xray = new HintOnOff(12, 52, -1, false,
            "maikuaidoufu_masa_tool.button.xray_render",
            Configs.XRAY_HIGHLIGHTS.getBooleanValue());
        xray.setHoverStrings(StringUtils.translate("maikuaidoufu_masa_tool.hover.xray_render"));
        this.addButton(xray, (button, mouseButton) ->
        {
            Configs.XRAY_HIGHLIGHTS.setBooleanValue(!Configs.XRAY_HIGHLIGHTS.getBooleanValue());
            Configs.saveConfig();
            initGui();
        });
    }
}
