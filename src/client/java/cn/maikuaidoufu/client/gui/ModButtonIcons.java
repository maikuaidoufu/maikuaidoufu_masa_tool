package cn.maikuaidoufu.client.gui;

import cn.maikuaidoufu.MasaToolMod;
import fi.dy.masa.malilib.gui.interfaces.IGuiIcon;
import fi.dy.masa.malilib.render.GuiContext;
import fi.dy.masa.malilib.render.RenderUtils;
import net.minecraft.resources.Identifier;

/**
 * Original three-state (disabled / normal / hovered) pixel art drawn for this
 * mod: a red round media pause button for region suppression and adjustment
 * sliders for the configuration menu. Both designs keep one transparent pixel
 * of padding inside their 14x14 cell so they stay visually centered.
 */
public enum ModButtonIcons implements IGuiIcon
{
    REGION_SUPPRESSION("textures/gui/button_region_suppression.png"),
    CONFIGURATION("textures/gui/button_configuration.png");

    private static final int WIDTH = 14;
    private static final int HEIGHT = 14;

    private final Identifier texture;

    ModButtonIcons(String path)
    {
        this.texture = Identifier.fromNamespaceAndPath(MasaToolMod.MOD_ID, path);
    }

    @Override
    public int getWidth()
    {
        return WIDTH;
    }

    @Override
    public int getHeight()
    {
        return HEIGHT;
    }

    @Override
    public int getU()
    {
        return 0;
    }

    @Override
    public int getV()
    {
        return 0;
    }

    @Override
    public void renderAt(GuiContext context, int x, int y, float zLevel, boolean enabled, boolean hovered)
    {
        int u = (enabled ? WIDTH : 0) + (hovered ? WIDTH : 0);
        RenderUtils.drawTexturedRect(context, this.texture, x, y, u, 0, WIDTH, HEIGHT, zLevel);
    }

    @Override
    public Identifier getTexture()
    {
        return this.texture;
    }
}
