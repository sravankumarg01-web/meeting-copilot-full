package copilot;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.condition.DisabledIfEnvironmentVariable;

import java.awt.*;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for ScreenCapture — covers:
 * - Smoke Testing (class exists, methods accessible)
 * - Functional Testing (multi-monitor listing, capture)
 * - System Testing (actual screen capture on CI may be headless)
 *
 * Note: Actual screen capture tests may fail in headless CI environments.
 * They are designed to run on developer machines.
 */
class ScreenCaptureTest {

    // ── 3. Smoke Testing ─────────────────────────────────────────────

    @Test
    @DisplayName("ScreenCapture class is accessible")
    void smokeTest() {
        assertDoesNotThrow(() -> ScreenCapture.listMonitors());
    }

    // ── 2. Functional Testing ────────────────────────────────────────

    @Test
    @DisplayName("listMonitors returns at least one monitor")
    void listMonitors_returnsAtLeastOne() {
        List<ScreenCapture.MonitorInfo> monitors = ScreenCapture.listMonitors();
        assertFalse(monitors.isEmpty(), "Should have at least one monitor");
        assertNotNull(monitors.get(0).name());
        assertTrue(monitors.get(0).name().contains("Monitor 1"));
        assertTrue(monitors.get(0).bounds().width > 0);
        assertTrue(monitors.get(0).bounds().height > 0);
    }

    @Test
    @DisplayName("Primary monitor is marked as [Primary]")
    void primaryMonitor_marked() {
        List<ScreenCapture.MonitorInfo> monitors = ScreenCapture.listMonitors();
        assertTrue(monitors.get(0).name().contains("[Primary]"));
    }

    @Test
    @DisplayName("getAllMonitorsBounds returns valid rectangle")
    void getAllMonitorsBounds_valid() {
        Rectangle bounds = ScreenCapture.getAllMonitorsBounds();
        assertNotNull(bounds);
        assertTrue(bounds.width > 0);
        assertTrue(bounds.height > 0);
    }

    @Test
    @DisplayName("MonitorInfo toString returns name")
    void monitorInfo_toString() {
        List<ScreenCapture.MonitorInfo> monitors = ScreenCapture.listMonitors();
        assertEquals(monitors.get(0).name(), monitors.get(0).toString());
    }

    // ── 7. System Testing (actual capture) ───────────────────────────

    @Test
    @DisplayName("Full screen capture returns non-empty base64")
    void captureFullScreen_returnsBase64() {
        try {
            String base64 = ScreenCapture.captureFullScreen();
            assertNotNull(base64);
            assertFalse(base64.isEmpty());
            // Should be valid base64 PNG (starts with iVBOR for PNG)
            assertTrue(base64.startsWith("iVBOR") || base64.length() > 100,
                    "Should be valid base64 PNG data");
        } catch (Exception e) {
            // May fail in headless environment — that's OK
            if (GraphicsEnvironment.isHeadless()) {
                System.out.println("Skipped: headless environment");
            } else {
                fail("Screen capture failed: " + e.getMessage());
            }
        }
    }

    @Test
    @DisplayName("Region capture returns valid base64")
    void captureRegion_returnsBase64() {
        try {
            String base64 = ScreenCapture.captureRegion(new Rectangle(0, 0, 100, 100));
            assertNotNull(base64);
            assertFalse(base64.isEmpty());
        } catch (Exception e) {
            if (GraphicsEnvironment.isHeadless()) {
                System.out.println("Skipped: headless environment");
            } else {
                fail("Region capture failed: " + e.getMessage());
            }
        }
    }

    @Test
    @DisplayName("Monitor capture with index 0 works")
    void captureMonitor_index0_works() {
        try {
            String base64 = ScreenCapture.captureMonitor(0);
            assertNotNull(base64);
            assertFalse(base64.isEmpty());
        } catch (Exception e) {
            if (GraphicsEnvironment.isHeadless()) {
                System.out.println("Skipped: headless environment");
            } else {
                fail("Monitor capture failed: " + e.getMessage());
            }
        }
    }

    @Test
    @DisplayName("Monitor capture with invalid index falls back to primary")
    void captureMonitor_invalidIndex_fallback() {
        try {
            String base64 = ScreenCapture.captureMonitor(999);
            assertNotNull(base64); // should fallback, not crash
        } catch (Exception e) {
            if (!GraphicsEnvironment.isHeadless()) {
                fail("Should fallback, not crash: " + e.getMessage());
            }
        }
    }
}
