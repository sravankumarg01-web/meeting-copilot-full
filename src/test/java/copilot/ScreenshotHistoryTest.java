package copilot;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;

import java.lang.reflect.Field;
import java.nio.file.*;
import java.util.Base64;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for ScreenshotHistory — covers:
 * - Functional Testing (add/delete/clear/getBase64)
 * - Database Testing (file persistence)
 * - Regression Testing (limits, edge cases)
 */
class ScreenshotHistoryTest {

    private ScreenshotHistory history;

    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() throws Exception {
        history = new ScreenshotHistory();
        // Override screenshot dir
        Field field = ScreenshotHistory.class.getDeclaredField("screenshotDir");
        field.setAccessible(true);
        field.set(history, tempDir);
        // Clear internal history list
        Field historyField = ScreenshotHistory.class.getDeclaredField("history");
        historyField.setAccessible(true);
        ((java.util.List<?>) historyField.get(history)).clear();
    }

    // ── 4. Sanity Testing ────────────────────────────────────────────

    @Test
    @DisplayName("Empty history returns empty list")
    void empty_noEntries() {
        assertEquals(0, history.getHistory().size());
    }

    // ── 2. Functional Testing ────────────────────────────────────────

    @Test
    @DisplayName("Add screenshot creates entry and file")
    void addScreenshot_createsEntry() {
        // Create a minimal valid PNG as base64
        String fakeBase64 = Base64.getEncoder().encodeToString(new byte[]{(byte)0x89, 0x50, 0x4E, 0x47});

        ScreenshotHistory.ScreenshotEntry entry = history.addScreenshot(fakeBase64, "Full Screen");

        assertNotNull(entry);
        assertEquals("Full Screen", entry.source);
        assertTrue(entry.timestamp > 0);
        assertNotNull(entry.filename);
        assertTrue(entry.filename.startsWith("screenshot_"));

        assertEquals(1, history.getHistory().size());
        // File should exist on disk
        assertTrue(Files.exists(tempDir.resolve(entry.filename)));
    }

    @Test
    @DisplayName("Get base64 returns stored image data")
    void getBase64_returnsData() {
        String original = Base64.getEncoder().encodeToString("test-image-data".getBytes());
        ScreenshotHistory.ScreenshotEntry entry = history.addScreenshot(original, "Test");

        String retrieved = history.getBase64(entry.filename);
        assertEquals(original, retrieved);
    }

    @Test
    @DisplayName("Delete removes entry and file")
    void delete_removesEntryAndFile() {
        String data = Base64.getEncoder().encodeToString("data".getBytes());
        ScreenshotHistory.ScreenshotEntry entry = history.addScreenshot(data, "Test");
        String filename = entry.filename;

        history.delete(filename);

        assertEquals(0, history.getHistory().size());
        assertFalse(Files.exists(tempDir.resolve(filename)));
    }

    @Test
    @DisplayName("Clear all removes everything")
    void clearAll_removesAll() {
        String data = Base64.getEncoder().encodeToString("d".getBytes());
        history.addScreenshot(data, "A");
        history.addScreenshot(data, "B");
        history.addScreenshot(data, "C");

        assertEquals(3, history.getHistory().size());
        history.clearAll();
        assertEquals(0, history.getHistory().size());
    }

    @Test
    @DisplayName("Set analysis result persists on entry")
    void setAnalysisResult_persists() {
        String data = Base64.getEncoder().encodeToString("img".getBytes());
        ScreenshotHistory.ScreenshotEntry entry = history.addScreenshot(data, "Test");
        history.setAnalysisResult(entry, "This is a code problem about binary search");

        assertEquals("This is a code problem about binary search", entry.analysisResult);
    }

    @Test
    @DisplayName("History is returned newest first")
    void history_newestFirst() throws InterruptedException {
        String data = Base64.getEncoder().encodeToString("x".getBytes());
        history.addScreenshot(data, "First");
        Thread.sleep(50);
        history.addScreenshot(data, "Second");

        List<ScreenshotHistory.ScreenshotEntry> entries = history.getHistory();
        assertEquals(2, entries.size());
        assertEquals("Second", entries.get(0).source);
        assertEquals("First", entries.get(1).source);
    }

    // ── 5. Regression Testing ────────────────────────────────────────

    @Test
    @DisplayName("getBase64 for non-existent file returns null")
    void getBase64_nonExistent_null() {
        assertNull(history.getBase64("does_not_exist.png"));
    }

    @Test
    @DisplayName("Delete non-existent file does not crash")
    void delete_nonExistent_noCrash() {
        assertDoesNotThrow(() -> history.delete("nope.png"));
    }

    @Test
    @DisplayName("setAnalysisResult with null entry does nothing")
    void setAnalysisResult_nullEntry() {
        assertDoesNotThrow(() -> history.setAnalysisResult(null, "result"));
    }

    @Test
    @DisplayName("Entry getDisplayTime returns formatted string")
    void entry_getDisplayTime() {
        String data = Base64.getEncoder().encodeToString("x".getBytes());
        ScreenshotHistory.ScreenshotEntry entry = history.addScreenshot(data, "Test");

        String time = entry.getDisplayTime();
        assertNotNull(time);
        assertFalse(time.isBlank());
    }

    @Test
    @DisplayName("History list is unmodifiable")
    void historyList_unmodifiable() {
        assertThrows(UnsupportedOperationException.class, () ->
                history.getHistory().add(new ScreenshotHistory.ScreenshotEntry()));
    }
}
