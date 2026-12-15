package cn.maikuaidoufu.client.gui;

import cn.maikuaidoufu.client.ClientGroupStore;
import cn.maikuaidoufu.client.GroupStoreListener;
import cn.maikuaidoufu.region.RegionEntry;
import cn.maikuaidoufu.region.RegionGroup;
import fi.dy.masa.malilib.gui.GuiBase;
import fi.dy.masa.malilib.gui.GuiListBase;
import fi.dy.masa.malilib.gui.button.ButtonGeneric;
import fi.dy.masa.malilib.gui.interfaces.ISelectionListener;
import fi.dy.masa.malilib.render.GuiContext;
import fi.dy.masa.malilib.util.StringUtils;
import java.util.UUID;
import net.minecraft.client.gui.screens.Screen;

public final class GuiGroupDetail
    extends GuiListBase<RegionEntry, WidgetEntry, WidgetEntryList>
    implements ISelectionListener<RegionEntry>, GroupStoreListener
{
    private static final int LIST_Y = 50;
    private static final int BOTTOM_MARGIN = 24;

    private final UUID groupId;
    private final Screen parent;

    public GuiGroupDetail(UUID groupId, Screen parent)
    {
        super(12, LIST_Y);
        this.groupId = groupId;
        this.parent = parent;
        setParent(parent);
        RegionGroup group = ClientGroupStore.group(groupId);
        setTitle(group == null
            ? StringUtils.translate("maikuaidoufu_masa_tool.title.regions")
            : group.defaultGroup()
                ? StringUtils.translate("maikuaidoufu_masa_tool.group.default")
                : group.name());
    }

    public UUID getGroupId()
    {
        return this.groupId;
    }

    private RegionGroup group()
    {
        return ClientGroupStore.group(this.groupId);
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
        RegionGroup group = group();

        if (group == null)
        {
            GuiBase.openGui(new GuiGroupList(this.parentForGroupList()));
            return;
        }

        super.initGui();
        clearWidgets();
        clearButtons();
        setTitle(group.defaultGroup()
            ? StringUtils.translate("maikuaidoufu_masa_tool.group.default")
            : group.name());
        createHeader(group);
        setListPosition(12, LIST_Y);
        reCreateListWidget();
        getListWidget().refreshEntries();
    }

    private void createHeader(RegionGroup group)
    {
        int y = 26;

        boolean canAdd = ClientGroupStore.canCreateEntry(group);
        int right = getScreenWidth() - 10;
        ButtonGeneric add = new HintButton(right, y, -1, 20,
            StringUtils.translate("maikuaidoufu_masa_tool.button.create_entry"));
        add.setX(right - add.getWidth());
        add.setEnabled(canAdd);
        GuiHints.set(add, canAdd ? "" : StringUtils.translate("maikuaidoufu_masa_tool.hover.no_permission"));
        addButton(add, (button, mouseButton) ->
            GuiBase.openGui(new GuiCreateEntry(group.id(), this)));
    }

    @Override
    protected WidgetEntryList createListWidget(int x, int y)
    {
        return new WidgetEntryList(x, y, getBrowserWidth(), getBrowserHeight(), this);
    }

    @Override
    protected ISelectionListener<RegionEntry> getSelectionListener()
    {
        return this;
    }

    @Override
    public void onSelectionChange(RegionEntry entry)
    {
    }

    @Override
    public void drawContents(GuiContext ctx, int mouseX, int mouseY, float partialTicks)
    {
        super.drawContents(ctx, mouseX, mouseY, partialTicks);
        RegionGroup group = group();

        if (group != null)
        {
            String status = StringUtils.translate(
                "maikuaidoufu_masa_tool.status.region_count", group.entries().size());
            drawString(ctx, status, 12, 32, 0xFFAAAAAA);
        }
    }

    @Override
    public void onGroupsChanged()
    {
        if (group() == null)
        {
            GuiBase.openGui(new GuiGroupList(this.parentForGroupList()));
        }
        else
        {
            initGui();
        }
    }

    private Screen parentForGroupList()
    {
        return this.parent instanceof GuiBase parentGui ? parentGui.getParent() : null;
    }

}
