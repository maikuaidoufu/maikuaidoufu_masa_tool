package cn.maikuaidoufu.client.gui;

import fi.dy.masa.malilib.gui.button.ButtonOnOff;
import fi.dy.masa.malilib.util.StringUtils;
import net.minecraft.client.input.MouseButtonEvent;

/**
 * On/off button variant of {@link HintButton}. Unlike MaLiLib's default
 * ON/OFF wording, this uses the mod's localized yes/no values so every toggle
 * reads as "启用：是/否" or "线框：是/否".
 */
public class HintOnOff extends ButtonOnOff
{
    public HintOnOff(int x, int y, int width, boolean rightAlign, String translationKey, boolean state)
    {
        super(x, y, width, rightAlign, translationKey, state);
    }

    @Override
    public void updateDisplayString(boolean state)
    {
        String valueKey = state ? "maikuaidoufu_masa_tool.label.yes" : "maikuaidoufu_masa_tool.label.no";
        this.setDisplayString(StringUtils.translate(this.translationKey, StringUtils.translate(valueKey)));
    }

    @Override
    public boolean isMouseOver(int mouseX, int mouseY)
    {
        return this.visible
            && mouseX >= this.x && mouseX < this.x + this.width
            && mouseY >= this.y && mouseY < this.y + this.height;
    }

    @Override
    protected boolean onMouseClickedImpl(MouseButtonEvent event, boolean doubleClick)
    {
        return this.enabled && super.onMouseClickedImpl(event, doubleClick);
    }
}
