package cn.maikuaidoufu.client.gui;

import cn.maikuaidoufu.MasaToolMod;
import cn.maikuaidoufu.client.Configs;
import fi.dy.masa.malilib.gui.GuiConfigsBase;
import fi.dy.masa.malilib.gui.button.ButtonGeneric;
import fi.dy.masa.malilib.util.StringUtils;
import java.util.List;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;

/**
 * Litematica-style configuration screen: text-sized category tabs in one row
 * at the top, followed by the config list. The magnifier toggles the search
 * box; on this screen it also carries a keybind capture button so a bound
 * hotkey can be used as the search parameter. Rendering and hotkeys share
 * this screen instead of being separate sub-menus. Escape returns to the
 * parent menu.
 */
public final class GuiConfigMenu extends GuiConfigsBase
{
    private enum Tab
    {
        RENDER("maikuaidoufu_masa_tool.config_menu.render"),
        HOTKEYS("maikuaidoufu_masa_tool.config_menu.hotkeys");

        private final String translationKey;

        Tab(String translationKey)
        {
            this.translationKey = translationKey;
        }
    }

    private Tab tab;

    public GuiConfigMenu(Screen parent)
    {
        super(10, 50, MasaToolMod.MOD_ID, parent, "maikuaidoufu_masa_tool.title.config_menu");
        this.setParent(parent);
        // Restore the last selected tab; fresh configs default to Rendering.
        this.tab = Configs.CONFIG_MENU_TAB.getIntegerValue() == Tab.HOTKEYS.ordinal()
            ? Tab.HOTKEYS
            : Tab.RENDER;
    }

    @Override
    public void initGui()
    {
        super.initGui();

        int x = 10;

        for (Tab tab : Tab.values())
        {
            String label = StringUtils.translate(tab.translationKey);
            // Width follows the text only, like Litematica's category tabs.
            int width = this.getStringWidth(label) + 16;
            ButtonGeneric button = new ButtonGeneric(x, 26, width, 20, label);
            button.setEnabled(tab != this.tab);
            this.addButton(button, (clicked, mouseButton) ->
            {
                this.tab = tab;
                Configs.CONFIG_MENU_TAB.setIntegerValue(tab.ordinal());
                Configs.saveConfig();
                this.initGui();
            });
            x += width + 2;
        }
    }

    @Override
    protected boolean useKeybindSearch()
    {
        // MaLiLib then uses WidgetSearchBarConfigs: search box + a right-side
        // keybind button (shows "无" until a key is captured) as search input.
        return true;
    }

    @Override
    public List<ConfigOptionWrapper> getConfigs()
    {
        return switch (this.tab)
        {
            case RENDER -> ConfigOptionWrapper.createFor(List.of(Configs.XRAY_HIGHLIGHTS));
            case HOTKEYS -> ConfigOptionWrapper.createFor(List.of(Configs.OPEN_GUI, Configs.OPEN_REGIONS));
        };
    }

    @Override
    public boolean onKeyTyped(KeyEvent event)
    {
        // GuiListBase normally lets an open search bar swallow Escape first.
        // Here Escape always goes back to the parent menu.
        if (event.key() == 256 && !event.hasShiftDown() && this.activeKeybindButton == null)
        {
            this.closeGui(true);
            return true;
        }

        return super.onKeyTyped(event);
    }
}
