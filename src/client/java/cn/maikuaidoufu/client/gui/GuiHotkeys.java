package cn.maikuaidoufu.client.gui;

import cn.maikuaidoufu.MasaToolMod;
import cn.maikuaidoufu.client.Configs;
import fi.dy.masa.malilib.gui.GuiBase;
import fi.dy.masa.malilib.gui.GuiConfigsBase;
import fi.dy.masa.malilib.gui.button.ButtonGeneric;
import fi.dy.masa.malilib.util.StringUtils;
import java.util.List;

public final class GuiHotkeys extends GuiConfigsBase
{
    public GuiHotkeys()
    {
        super(10, 50, MasaToolMod.MOD_ID, null, "maikuaidoufu_masa_tool.title.hotkeys");
    }

    @Override
    public void initGui()
    {
        super.initGui();
        ButtonGeneric back = new ButtonGeneric(10, 26, -1, 20,
            StringUtils.translate("maikuaidoufu_masa_tool.button.back"));
        this.addButton(back, (button, mouseButton) -> GuiBase.openGui(new GuiConfigMenu()));
    }

    @Override
    public List<ConfigOptionWrapper> getConfigs()
    {
        return ConfigOptionWrapper.createFor(List.of(Configs.OPEN_GUI));
    }
}
