package copilot;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;

import java.lang.reflect.Field;
import java.nio.file.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for SettingsManager — covers:
 * - Functional Testing (get/set/defaults)
 * - Database Testing (JSON persistence)
 * - Sanity Testing (basic load/save)
 * - Regression Testing (type conversion edge cases)
 */
class SettingsManagerTest {

    private SettingsManager settings;

    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() throws Exception {
        settings = new SettingsManager();
        // Override settings file path to temp dir
        Field field = SettingsManager.class.getDeclaredField("settingsFile");
        field.setAccessible(true);
        field.set(settings, tempDir.resolve("settings.json"));
    }

    // ── 4. Sanity Testing ────────────────────────────────────────────

    @Test
    @DisplayName("Default values are loaded on construction")
    void defaults_loadedOnConstruction() {
        // After resetToDefaults, all should be at default values
        settings.resetToDefaults();
        assertEquals("true", settings.get("general.alwaysOnTop"));
        assertEquals("0.85", settings.get("appearance.opacity"));
        assertEquals("12", settings.get("appearance.fontSize"));
        assertEquals("FREELLM", settings.get("ai.defaultProvider"));
    }

    @Test
    @DisplayName("Get returns empty string for unknown key")
    void get_unknownKey_returnsEmpty() {
        assertEquals("", settings.get("nonexistent.key"));
    }

    // ── 2. Functional Testing ────────────────────────────────────────

    @Test
    @DisplayName("Set and get string value")
    void setAndGet_string() {
        settings.set("test.key", "hello");
        assertEquals("hello", settings.get("test.key"));
    }

    @Test
    @DisplayName("Set and get int value")
    void setAndGet_int() {
        settings.set("test.number", 42);
        assertEquals(42, settings.getInt("test.number"));
    }

    @Test
    @DisplayName("Set and get double value")
    void setAndGet_double() {
        settings.set("test.decimal", 3.14);
        assertEquals(3.14, settings.getDouble("test.decimal"), 0.001);
    }

    @Test
    @DisplayName("Set and get boolean value")
    void setAndGet_boolean() {
        settings.set("test.flag", true);
        assertTrue(settings.getBool("test.flag"));

        settings.set("test.flag", false);
        assertFalse(settings.getBool("test.flag"));
    }

    @Test
    @DisplayName("getInt returns 0 for non-numeric value")
    void getInt_nonNumeric_returnsZero() {
        settings.set("test.bad", "not-a-number");
        assertEquals(0, settings.getInt("test.bad"));
    }

    @Test
    @DisplayName("getDouble returns 0 for non-numeric value")
    void getDouble_nonNumeric_returnsZero() {
        settings.set("test.bad", "abc");
        assertEquals(0.0, settings.getDouble("test.bad"), 0.001);
    }

    @Test
    @DisplayName("getBool is case-insensitive")
    void getBool_caseInsensitive() {
        settings.set("test.flag", "TRUE");
        assertTrue(settings.getBool("test.flag"));

        settings.set("test.flag", "True");
        assertTrue(settings.getBool("test.flag"));
    }

    @Test
    @DisplayName("getDefault returns original default value")
    void getDefault_returnsOriginal() {
        settings.set("appearance.opacity", "0.5"); // override
        assertEquals("0.85", settings.getDefault("appearance.opacity")); // original
    }

    @Test
    @DisplayName("getAll returns copy of all settings")
    void getAll_returnsCopy() {
        var all = settings.getAll();
        assertNotNull(all);
        assertTrue(all.size() > 20); // should have all defaults
        all.put("injected", "value"); // modify copy
        assertNotEquals("value", settings.get("injected")); // original unchanged
    }

    // ── 9. Database/Storage Testing ──────────────────────────────────

    @Test
    @DisplayName("Save and load preserves custom values")
    void saveAndLoad_preservesValues() throws Exception {
        settings.set("custom.setting", "myvalue");
        settings.set("appearance.opacity", "0.5");
        settings.save();

        // Create new instance pointing to same file
        SettingsManager settings2 = new SettingsManager();
        Field field = SettingsManager.class.getDeclaredField("settingsFile");
        field.setAccessible(true);
        field.set(settings2, tempDir.resolve("settings.json"));
        settings2.load();

        assertEquals("myvalue", settings2.get("custom.setting"));
        assertEquals("0.5", settings2.get("appearance.opacity"));
    }

    @Test
    @DisplayName("Save only persists non-default values")
    void save_onlyNonDefaults() throws Exception {
        // Don't change anything
        settings.save();

        // File should be small — just "{}" or near-empty
        String content = Files.readString(tempDir.resolve("settings.json"));
        assertNotNull(content);
        // Should NOT contain default values
        assertFalse(content.contains("general.alwaysOnTop"));
    }

    @Test
    @DisplayName("Reset to defaults clears all custom settings")
    void resetToDefaults_clearsCustom() {
        settings.set("appearance.opacity", "0.1");
        settings.set("custom.key", "value");
        settings.resetToDefaults();

        assertEquals("0.85", settings.get("appearance.opacity")); // back to default
        assertEquals("", settings.get("custom.key")); // gone
    }

    // ── 5. Regression Testing ────────────────────────────────────────

    @Test
    @DisplayName("Load from non-existent file does not crash")
    void load_nonExistentFile_noCrash() {
        assertDoesNotThrow(() -> settings.load());
    }

    @Test
    @DisplayName("All expected default keys exist")
    void allDefaultKeys_exist() {
        // Verify critical settings categories
        assertNotEquals("", settings.get("general.alwaysOnTop"));
        assertNotEquals("", settings.get("appearance.theme"));
        assertNotEquals("", settings.get("audio.defaultSTT"));
        assertNotEquals("", settings.get("ai.defaultProvider"));
        assertNotEquals("", settings.get("screen.maxCaptureWidth"));
        assertNotEquals("", settings.get("privacy.lockEnabled"));
        assertNotEquals("", settings.get("shortcuts.toggleStealth"));
    }
}
