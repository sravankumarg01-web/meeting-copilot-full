package copilot;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for ThemeManager — covers:
 * - Smoke Testing (all themes exist)
 * - Functional Testing (color palette completeness)
 * - Sanity Testing (theme switching)
 */
class ThemeManagerTest {

    @AfterEach
    void resetTheme() {
        ThemeManager.setTheme(ThemeManager.Theme.DARK);
    }

    @Test
    @DisplayName("All 5 themes exist")
    void allThemesExist() {
        assertEquals(5, ThemeManager.Theme.values().length);
    }

    @Test
    @DisplayName("Default theme is DARK")
    void defaultTheme_isDark() {
        assertEquals(ThemeManager.Theme.DARK, ThemeManager.getTheme());
    }

    @ParameterizedTest
    @EnumSource(ThemeManager.Theme.class)
    @DisplayName("Every theme has a label and description")
    void everyTheme_hasLabelAndDescription(ThemeManager.Theme theme) {
        assertNotNull(theme.label);
        assertNotNull(theme.description);
        assertFalse(theme.label.isBlank());
    }

    @ParameterizedTest
    @EnumSource(ThemeManager.Theme.class)
    @DisplayName("Every theme produces a valid Colors object")
    void everyTheme_producesValidColors(ThemeManager.Theme theme) {
        ThemeManager.setTheme(theme);
        ThemeManager.Colors colors = ThemeManager.getColors();

        assertNotNull(colors);
        assertNotNull(colors.bgGlass);
        assertNotNull(colors.bgCard);
        assertNotNull(colors.bgInput);
        assertNotNull(colors.fgText);
        assertNotNull(colors.fgDim);
        assertNotNull(colors.accent);
        assertNotNull(colors.green);
        assertNotNull(colors.blue);
        assertNotNull(colors.yellow);
        assertNotNull(colors.red);
        assertNotNull(colors.orange);
        assertNotNull(colors.border);
    }

    @Test
    @DisplayName("Theme switching works")
    void themeSwitching() {
        ThemeManager.setTheme(ThemeManager.Theme.OCEAN);
        assertEquals(ThemeManager.Theme.OCEAN, ThemeManager.getTheme());

        ThemeManager.Colors oceanColors = ThemeManager.getColors();
        ThemeManager.setTheme(ThemeManager.Theme.ROSE);
        ThemeManager.Colors roseColors = ThemeManager.getColors();

        // Different themes should have different accent colors
        assertNotEquals(oceanColors.accent.getRGB(), roseColors.accent.getRGB());
    }

    @Test
    @DisplayName("Theme toString returns label")
    void toString_returnsLabel() {
        assertEquals("Dark Glass", ThemeManager.Theme.DARK.toString());
        assertEquals("Ocean", ThemeManager.Theme.OCEAN.toString());
    }
}
