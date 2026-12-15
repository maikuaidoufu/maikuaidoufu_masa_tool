package cn.maikuaidoufu;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

/**
 * Locks in the menu wording requested for the refactored main menu, config
 * pages and region controls so stale labels do not creep back in.
 */
class UiLabelsTest
{
    private static final String NS = "maikuaidoufu_masa_tool.";

    @Test
    void chineseAndEnglishHaveExactlyTheSameKeys() throws Exception
    {
        assertEquals(load("zh_cn").keySet(), load("en_us").keySet());
    }

    @Test
    void chineseMenuAndToggleLabelsMatchRequest()
    {
        JsonObject zh = loadUnchecked("zh_cn");
        assertEquals("Doufu's Masa Tool v%s 主菜单", zh.get(NS + "title.main_menu").getAsString());
        assertEquals("区域侦测器禁用", zh.get(NS + "main_menu.regions").getAsString());
        assertEquals("配置菜单", zh.get(NS + "main_menu.config").getAsString());
        assertEquals("B站：买块豆腐撞死算了", zh.get(NS + "main_menu.author").getAsString());
        assertEquals("渲染", zh.get(NS + "config_menu.render").getAsString());
        assertEquals("热键", zh.get(NS + "config_menu.hotkeys").getAsString());
        assertEquals("启用: %s", zh.get(NS + "button.enabled").getAsString());
        assertEquals("线框: %s", zh.get(NS + "button.wireframe").getAsString());
        assertEquals("§a是§r", zh.get(NS + "label.yes").getAsString());
        assertEquals("§c否§r", zh.get(NS + "label.no").getAsString());
        assertEquals("共 %s 个分组", zh.get(NS + "status.group_count").getAsString());
        assertEquals("共 %s 个区域", zh.get(NS + "status.region_count").getAsString());
        assertEquals("打开界面", zh.get(NS + "config.name.open_gui").getAsString());
        assertEquals("打开区域侦测器禁用", zh.get(NS + "config.name.open_regions").getAsString());
        assertEquals("§c模组Doufu's Masa Tool所需的最低权限为%s", zh.get(NS + "message.permission_required").getAsString());

        for (String removed : new String[] {
            "button.switch", "button.highlight", "button.render_highlights",
            "button.back", "button.xray_render", "hover.xray_render", "title.hotkeys", "title.render",
            "button.rename", "button.save", "title.rename", "general.version",
            "message.no_permission", "message.config_reloaded", "gui.no_view_permission",
            "tab.regions", "tab.hotkeys", "tab.general", "label.source", "title"
        })
        {
            assertFalse(zh.has(NS + removed), "stale translation key " + removed);
        }
    }

    private static JsonObject load(String language) throws Exception
    {
        String path = "/assets/maikuaidoufu_masa_tool/lang/" + language + ".json";

        try (InputStream in = UiLabelsTest.class.getResourceAsStream(path))
        {
            assertNotNull(in, "missing resource " + path);
            return JsonParser.parseString(new String(in.readAllBytes(), StandardCharsets.UTF_8)).getAsJsonObject();
        }
    }

    private static JsonObject loadUnchecked(String language)
    {
        try
        {
            return load(language);
        }
        catch (Exception e)
        {
            throw new AssertionError(e);
        }
    }
}
