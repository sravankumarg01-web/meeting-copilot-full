package copilot;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for AnswerMode enum — covers:
 * - Smoke Testing (enum integrity)
 * - Functional Testing (prompt suffixes)
 * - Sanity Testing (completeness)
 */
class AnswerModeTest {

    // ── 3. Smoke Testing ─────────────────────────────────────────────

    @Test
    @DisplayName("All 10 answer modes exist")
    void allModesExist() {
        assertEquals(10, AnswerMode.values().length);
    }

    @Test
    @DisplayName("Mode names are correct")
    void modeNames() {
        assertNotNull(AnswerMode.AUTO);
        assertNotNull(AnswerMode.SHORT);
        assertNotNull(AnswerMode.DETAILED);
        assertNotNull(AnswerMode.INTERVIEW);
        assertNotNull(AnswerMode.TECHNICAL);
        assertNotNull(AnswerMode.BULLETS);
        assertNotNull(AnswerMode.STEP_BY_STEP);
        assertNotNull(AnswerMode.GLANCE);
        assertNotNull(AnswerMode.CODING);
        assertNotNull(AnswerMode.SYSTEM_DESIGN);
    }

    // ── 2. Functional Testing ────────────────────────────────────────

    @ParameterizedTest
    @EnumSource(AnswerMode.class)
    @DisplayName("Every mode has a label and description")
    void everyMode_hasLabelAndDescription(AnswerMode mode) {
        assertNotNull(mode.label);
        assertFalse(mode.label.isBlank());
        assertNotNull(mode.description);
        assertFalse(mode.description.isBlank());
    }

    @Test
    @DisplayName("AUTO mode has empty prompt suffix")
    void autoMode_emptyPrompt() {
        assertEquals("", AnswerMode.AUTO.promptSuffix);
    }

    @ParameterizedTest
    @EnumSource(value = AnswerMode.class, names = "AUTO", mode = EnumSource.Mode.EXCLUDE)
    @DisplayName("Non-AUTO modes have non-empty prompt suffixes")
    void nonAutoModes_havePromptSuffix(AnswerMode mode) {
        assertNotNull(mode.promptSuffix);
        assertFalse(mode.promptSuffix.isBlank(), mode.name() + " should have a prompt suffix");
    }

    @Test
    @DisplayName("CODING mode prompt mentions complete runnable code")
    void codingMode_mentionsRunnable() {
        assertTrue(AnswerMode.CODING.promptSuffix.contains("COMPLETE"));
        assertTrue(AnswerMode.CODING.promptSuffix.contains("RUNNABLE"));
    }

    @Test
    @DisplayName("SYSTEM_DESIGN mode prompt mentions architecture sections")
    void systemDesignMode_mentionsSections() {
        assertTrue(AnswerMode.SYSTEM_DESIGN.promptSuffix.contains("Requirements"));
        assertTrue(AnswerMode.SYSTEM_DESIGN.promptSuffix.contains("Database"));
        assertTrue(AnswerMode.SYSTEM_DESIGN.promptSuffix.contains("Scalability"));
    }

    @Test
    @DisplayName("GLANCE mode prompt mentions ultra-compact")
    void glanceMode_mentionsCompact() {
        assertTrue(AnswerMode.GLANCE.promptSuffix.contains("ULTRA-COMPACT"));
    }

    @Test
    @DisplayName("toString returns label")
    void toString_returnsLabel() {
        assertEquals("Auto", AnswerMode.AUTO.toString());
        assertEquals("Coding", AnswerMode.CODING.toString());
        assertEquals("System Design", AnswerMode.SYSTEM_DESIGN.toString());
    }
}
