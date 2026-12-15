package cn.maikuaidoufu.client.gui;

import cn.maikuaidoufu.client.ClientActions;
import cn.maikuaidoufu.client.ClientGroupStore;
import cn.maikuaidoufu.client.GroupStoreListener;
import cn.maikuaidoufu.client.compat.LitematicaSupport;
import cn.maikuaidoufu.region.RegionGroup;
import fi.dy.masa.malilib.gui.GuiBase;
import fi.dy.masa.malilib.gui.GuiListBase;
import fi.dy.masa.malilib.gui.button.ButtonGeneric;
import fi.dy.masa.malilib.gui.interfaces.ISelectionListener;
import fi.dy.masa.malilib.render.GuiContext;
import fi.dy.masa.malilib.util.StringUtils;
import net.minecraft.client.gui.screens.Screen;

public final class GuiGroupList
    extends GuiListBase<RegionGroup, WidgetGroupEntry, WidgetGroupList>
    implements ISelectionListener<RegionGroup>, GroupStoreListener
{
    private static final int LIST_Y = 50;
    private static final int BOTTOM_MARGIN = 24;

    public GuiGroupList(Screen parent)
    {
        super(12, LIST_Y);
        setParent(parent);
        setTitle(StringUtils.translate("maikuaidoufu_masa_tool.title.regions"));
    }

    @Override
    protected int getBrowserWidth()
    {
        return getScreenWidth() - 24;
    }

    @Override
    protected int getBrowserHeight()
    {
        return getScreenHeight() - LIST_Y - BOTTOM_MARGIN;
    }

    @Override
    public void initGui()
    {
        super.initGui();
        clearWidgets();
        clearButtons();
        createTopButtons();

        if (ClientGroupStore.isConnected()
            && !ClientGroupStore.isAllowed())
        {
            addLabel(12, 48, getScreenWidth() - 24, 12, 0xFFFFAA55,
                StringUtils.translate("maikuaidoufu_masa_tool.message.permission_required",
                    ClientGroupStore.requiredPermissionLevel()));
        }

        if (!ClientGroupStore.isConnected())
        {
            ClientActions.requestSnapshot();
        }

        setListPosition(12, LIST_Y);
        reCreateListWidget();
        getListWidget().refreshEntries();
    }

    private void createTopButtons()
    {
        int right = getScreenWidth() - 10;

        String importLabel = StringUtils.translate("maikuaidoufu_masa_tool.button.import");
        int importWidth = getStringWidth(importLabel) + 20;
        ButtonGeneric importButton = new HintButton(right - importWidth, 26, importWidth, 20, importLabel);
        boolean available = LitematicaSupport.isAvailable();
        boolean permitted = ClientGroupStore.canCreate();
        importButton.setEnabled(available && permitted);
        GuiHints.set(importButton, !available
            ? StringUtils.translate("maikuaidoufu_masa_tool.hover.need_litematica")
            : !ClientGroupStore.isConnected()
                ? StringUtils.translate("maikuaidoufu_masa_tool.hover.not_connected")
                : !permitted ? StringUtils.translate("maikuaidoufu_masa_tool.hover.no_permission") : "");
        addButton(importButton, (button, mouseButton) -> GuiBase.openGui(new GuiPlacementPicker(this)));
    }

    @Override
    protected WidgetGroupList createListWidget(int x, int y)
    {
        return new WidgetGroupList(x, y, getBrowserWidth(), getBrowserHeight(), this);
    }

    @Override
    protected ISelectionListener<RegionGroup> getSelectionListener()
    {
        return this;
    }

    @Override
    public void onSelectionChange(RegionGroup entry)
    {
    }

    @Override
    public void drawContents(GuiContext ctx, int mouseX, int mouseY, float partialTicks)
    {
        super.drawContents(ctx, mouseX, mouseY, partialTicks);

        String status;

        if (!ClientGroupStore.isConnected())
        {
            status = StringUtils.translate("maikuaidoufu_masa_tool.status.waiting_server");
        }
        else
        {
            status = StringUtils.translate("maikuaidoufu_masa_tool.status.group_count", getListWidget().getCurrentEntries().size());
        }

        // Top row: group count flush left, "Import from Litematica..." flush right.
        drawString(ctx, status, 12, 32, 0xFFAAAAAA);

        if (ClientGroupStore.isConnected() && ClientGroupStore.isAllowed() && ClientGroupStore.groups().isEmpty())
        {
            String empty = StringUtils.translate("maikuaidoufu_masa_tool.status.no_groups");
            drawString(ctx, empty, getScreenWidth() / 2 - getStringWidth(empty) / 2, getScreenHeight() / 2, 0xFFAAAAAA);
        }
    }

    @Override
    public void onGroupsChanged()
    {
        initGui();
    }
}
