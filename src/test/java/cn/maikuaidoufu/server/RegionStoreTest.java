package cn.maikuaidoufu.server;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class RegionStoreTest
{
    @Test
    void schemaVersionDefaultsToLegacyVersionOne()
    {
        assertEquals(1, RegionStore.SCHEMA_VERSION);
        assertEquals(1, RegionStore.readSchemaVersion(new JsonObject()));
        assertEquals(1, RegionStore.readSchemaVersion(json("{\"version\":1}")));
        assertEquals(2, RegionStore.readSchemaVersion(json("{\"version\":2}")));
    }

    @Test
    void schemaVersionRejectsNonNumericAndNonPositiveValues()
    {
        assertThrows(IllegalArgumentException.class, () -> RegionStore.readSchemaVersion(json("{\"version\":\"two\"}")));
        assertThrows(IllegalArgumentException.class, () -> RegionStore.readSchemaVersion(json("{\"version\":0}")));
        assertThrows(IllegalArgumentException.class, () -> RegionStore.readSchemaVersion(json("{\"version\":-3}")));
        assertThrows(IllegalArgumentException.class, () -> RegionStore.readSchemaVersion(json("{\"version\":1.5}")));
        assertThrows(IllegalArgumentException.class, () -> RegionStore.readSchemaVersion(json("{\"version\":null}")));
    }

    @Test
    void backupIsRefreshedWhenNewInvalidDataIsFound(@TempDir Path tempDir) throws Exception
    {
        Path source = tempDir.resolve("regions.json");
        Path backup = tempDir.resolve("regions.json.bak");
        Files.writeString(source, "first-bad-data", StandardCharsets.UTF_8);
        RegionStore.backup(source);
        assertEquals("first-bad-data", Files.readString(backup, StandardCharsets.UTF_8));

        Files.writeString(source, "second-bad-data", StandardCharsets.UTF_8);
        RegionStore.backup(source);
        assertEquals("second-bad-data", Files.readString(backup, StandardCharsets.UTF_8));
    }

    private static JsonObject json(String text)
    {
        return JsonParser.parseString(text).getAsJsonObject();
    }
}
