package cn.maikuaidoufu.client.gui;

import cn.maikuaidoufu.client.ClientActions;
import cn.maikuaidoufu.client.ClientGroupStore;
import cn.maikuaidoufu.client.ClientHighlightStore;
import cn.maikuaidoufu.client.GroupStoreListener;
import cn.maikuaidoufu.region.RegionEntry;
import cn.maikuaidoufu.region.RegionGroup;
import fi.dy.masa.malilib.gui.GuiBase;
import fi.dy.masa.malilib.gui.GuiListBase;
import fi.dy.masa.malilib.gui.button.ButtonGeneric;
import fi.dy.masa.malilib.gui.interfaces.ISelectionListener;
import fi.dy.masa.malilib.util.StringUtils;
import java.util.UUID;
import net.minecraft.client.gui.screens.Screen;

public final class GuiGroupDetail
    extends GuiListBase<RegionEntry, WidgetEntry, WidgetEntryList>
    implements ISelectionListener<RegionEntry>, GroupStoreListener
{
    private final UUID groupId;
    private final Screen parent;

    public GuiGroupDetail(UUID groupId, Screen parent)
    {
        super(12, 64);
        this.groupId = groupId;
        this.parent = parent;
        setParent(parent);
        RegionGroup group = ClientGroupStore.group(groupId);
        setTitle(group == null
            ? StringUtils.translate("maikuaidoufu_masa_tool.title")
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
        return getScreenHeight() - 88;
    }

    @Override
    public void initGui()
    {
        RegionGroup group = group();

        if (group == null)
        {
            GuiBase.openGui(new GuiGroupList());
            return;
        }

        super.initGui();
        clearWidgets();
        clearButtons();
        setTitle(group.defaultGroup()
            ? StringUtils.translate("maikuaidoufu_masa_tool.group.default")
            : group.name());
        createHeader(group);
        setListPosition(12, 64);
        reCreateListWidget();
        getListWidget().refreshEntries();
    }

    private void createHeader(RegionGroup group)
    {
        int y = 26;
        int x = 12;

        ButtonGeneric back = new ButtonGeneric(x, y, -1, 20,
            StringUtils.translate("maikuaidoufu_masa_tool.button.back"));
        back.setX(x);
        addButton(back, (button, mouseButton) -> closeToParent());
        x = back.getX() + back.getWidth() + 4;

        if (!group.defaultGroup() && ClientGroupStore.canEditGroup(group))
        {
            ButtonGeneric rename = new ButtonGeneric(x, y, -1, 20,
                StringUtils.translate("maikuaidoufu_masa_tool.button.rename"));
            rename.setX(x);
            addButton(rename, (button, mouseButton) ->
                GuiBase.openGui(new GuiRenameGroup(group.id(), this)));
            x = rename.getX() + rename.getWidth() + 4;
        }

        boolean canMaster = ClientGroupStore.canEditGroup(group);
        HintOnOff master = new HintOnOff(x, y, -1, false,
            "maikuaidoufu_masa_tool.button.enabled", group.enabled());
        master.setEnabled(canMaster);
        GuiHints.set(master, canMaster ? "" : StringUtils.translate("maikuaidoufu_masa_tool.hover.no_permission"));
        addButton(master, (button, mouseButton) ->
            ClientActions.setGroupEnabled(group.id(), !group.enabled()));
        x = master.getX() + master.getWidth() + 4;

        HintOnOff highlight = new HintOnOff(x, y, -1, false,
            "maikuaidoufu_masa_tool.button.wireframe", ClientHighlightStore.groupOverride(group.id()));
        addButton(highlight, (button, mouseButton) ->
        {
            ClientHighlightStore.toggleGroup(group.id());
            initGui();
        });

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
    public void onGroupsChanged()
    {
        if (group() == null)
        {
            GuiBase.openGui(new GuiGroupList());
        }
        else
        {
            initGui();
        }
    }

    private void closeToParent()
    {
        if (this.parent != null)
        {
            this.mc.setScreen(this.parent);
        }
        else
        {
            this.onClose();
        }
    }
}
