package copilot;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.file.*;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for SessionManager — covers:
 * - Functional Testing (session lifecycle)
 * - Database/Storage Testing (JSON persistence)
 * - Regression Testing (edge cases)
 */
class SessionManagerTest {

    private SessionManager sessionManager;

    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() throws Exception {
        sessionManager = new SessionManager();
        // Override sessionsDir to use temp directory
        Field field = SessionManager.class.getDeclaredField("sessionsDir");
        field.setAccessible(true);
        field.set(sessionManager, tempDir);
    }

    // ── 2. Functional Testing ────────────────────────────────────────

    @Test
    @DisplayName("Start new session creates active session with valid ID")
    void startNew_createsActiveSession() {
        SessionManager.Session session = sessionManager.startNew();

        assertNotNull(session);
        assertNotNull(session.id);
        assertEquals(8, session.id.length());
        assertEquals("active", session.status);
        assertTrue(session.startTime > 0);
        assertEquals(0, session.endTime);
        assertNotNull(session.transcripts);
        assertNotNull(session.answers);
    }

    @Test
    @DisplayName("getCurrent returns null before start")
    void getCurrent_nullBeforeStart() {
        assertNull(sessionManager.getCurrent());
    }

    @Test
    @DisplayName("getCurrent returns active session after start")
    void getCurrent_returnsActiveSession() {
        sessionManager.startNew();
        assertNotNull(sessionManager.getCurrent());
        assertEquals("active", sessionManager.getCurrent().status);
    }

    @Test
    @DisplayName("Pause sets status to paused and saves")
    void pause_setsStatusAndSaves() {
        sessionManager.startNew();
        sessionManager.pause();

        assertEquals("paused", sessionManager.getCurrent().status);
        // Verify file was saved
        assertTrue(listSessionFiles().size() > 0);
    }

    @Test
    @DisplayName("Resume sets status back to active")
    void resume_setsStatusActive() {
        sessionManager.startNew();
        sessionManager.pause();
        sessionManager.resume();

        assertEquals("active", sessionManager.getCurrent().status);
    }

    @Test
    @DisplayName("End sets status to ended, saves, and clears current")
    void end_endsAndSavesSession() {
        sessionManager.startNew();
        String id = sessionManager.getCurrent().id;
        sessionManager.end();

        assertNull(sessionManager.getCurrent());
        List<SessionManager.SessionSummary> sessions = sessionManager.listSessions();
        assertEquals(1, sessions.size());
        assertEquals(id, sessions.get(0).id);
        assertEquals("ended", sessions.get(0).status);
    }

    @Test
    @DisplayName("End on null session does nothing")
    void end_nullSessionNoOp() {
        assertDoesNotThrow(() -> sessionManager.end());
    }

    @Test
    @DisplayName("Add transcript to active session")
    void addTranscript_addsToSession() {
        sessionManager.startNew();
        sessionManager.addTranscript("Hello, tell me about yourself");
        sessionManager.addTranscript("I have 5 years of experience");

        assertEquals(2, sessionManager.getCurrent().transcripts.size());
        assertEquals("Hello, tell me about yourself", sessionManager.getCurrent().transcripts.get(0).text);
    }

    @Test
    @DisplayName("Add transcript with no session does nothing")
    void addTranscript_noSessionNoOp() {
        assertDoesNotThrow(() -> sessionManager.addTranscript("test"));
    }

    @Test
    @DisplayName("Add answer tracks Q&A with provider info")
    void addAnswer_tracksQA() {
        sessionManager.startNew();
        sessionManager.addAnswer("🚀 FreeLLM ⚡", "What is Java?", "Java is a programming language...");

        assertEquals(1, sessionManager.getCurrent().answers.size());
        SessionManager.QAEntry qa = sessionManager.getCurrent().answers.get(0);
        assertEquals("🚀 FreeLLM ⚡", qa.provider);
        assertEquals("What is Java?", qa.question);
        assertTrue(qa.timestamp > 0);
    }

    @Test
    @DisplayName("Mark answer as important")
    void markImportant_setsFlag() {
        sessionManager.startNew();
        sessionManager.addAnswer("Test", "Q", "A");
        sessionManager.markImportant(0);

        assertTrue(sessionManager.getCurrent().answers.get(0).important);
    }

    @Test
    @DisplayName("Mark important with invalid index does nothing")
    void markImportant_invalidIndex() {
        sessionManager.startNew();
        assertDoesNotThrow(() -> sessionManager.markImportant(99));
    }

    // ── 9. Database/Storage Testing (JSON persistence) ───────────────

    @Test
    @DisplayName("Save and load session preserves all data")
    void saveAndLoad_preservesData() {
        sessionManager.startNew();
        sessionManager.addTranscript("First transcript");
        sessionManager.addAnswer("Gemini", "Question?", "Answer.");
        sessionManager.end();

        List<SessionManager.SessionSummary> sessions = sessionManager.listSessions();
        assertEquals(1, sessions.size());

        SessionManager.Session loaded = sessionManager.loadSession(sessions.get(0).filename);
        assertNotNull(loaded);
        assertEquals("ended", loaded.status);
        assertEquals(1, loaded.transcripts.size());
        assertEquals("First transcript", loaded.transcripts.get(0).text);
        assertEquals(1, loaded.answers.size());
        assertEquals("Question?", loaded.answers.get(0).question);
    }

    @Test
    @DisplayName("List sessions returns newest first")
    void listSessions_newestFirst() throws InterruptedException {
        sessionManager.startNew();
        sessionManager.end();
        Thread.sleep(50);
        sessionManager.startNew();
        sessionManager.end();

        List<SessionManager.SessionSummary> sessions = sessionManager.listSessions();
        assertEquals(2, sessions.size());
        assertTrue(sessions.get(0).startTime >= sessions.get(1).startTime);
    }

    @Test
    @DisplayName("Delete session removes file")
    void deleteSession_removesFile() {
        sessionManager.startNew();
        sessionManager.end();

        List<SessionManager.SessionSummary> sessions = sessionManager.listSessions();
        assertEquals(1, sessions.size());

        boolean deleted = sessionManager.deleteSession(sessions.get(0).filename);
        assertTrue(deleted);
        assertEquals(0, sessionManager.listSessions().size());
    }

    @Test
    @DisplayName("Delete all sessions clears everything")
    void deleteAll_clearsEverything() {
        sessionManager.startNew();
        sessionManager.end();
        sessionManager.startNew();
        sessionManager.end();

        assertEquals(2, sessionManager.listSessions().size());
        sessionManager.deleteAll();
        assertEquals(0, sessionManager.listSessions().size());
    }

    @Test
    @DisplayName("Load non-existent session returns null")
    void loadSession_nonExistent_returnsNull() {
        assertNull(sessionManager.loadSession("non_existent.json"));
    }

    // ── 5. Regression Testing (edge cases) ───────────────────────────

    @Test
    @DisplayName("Auto-save only saves active sessions")
    void autoSave_onlyActive() {
        sessionManager.startNew();
        sessionManager.pause(); // paused status
        long fileCountBefore = listSessionFiles().size();
        sessionManager.autoSave(); // should NOT save (status is paused)
        long fileCountAfter = listSessionFiles().size();
        // pause() already saved once, autoSave should not create new file
        assertEquals(fileCountBefore, fileCountAfter);
    }

    @Test
    @DisplayName("Export produces readable text format")
    void exportAsText_producesReadableOutput() {
        sessionManager.startNew();
        sessionManager.addTranscript("Hello world");
        sessionManager.addAnswer("Claude", "What is Spring?", "Spring is a framework...");
        SessionManager.Session session = sessionManager.getCurrent();
        session.endTime = session.startTime + 300000; // 5 minutes

        String export = sessionManager.exportAsText(session);

        assertNotNull(export);
        assertTrue(export.contains("MeetingCopilot Session Export"));
        assertTrue(export.contains("Hello world"));
        assertTrue(export.contains("What is Spring?"));
        assertTrue(export.contains("Spring is a framework"));
        assertTrue(export.contains("5 minutes"));
    }

    @Test
    @DisplayName("Search finds sessions by transcript content")
    void search_findsByTranscript() {
        sessionManager.startNew();
        sessionManager.addTranscript("microservices architecture");
        sessionManager.end();

        sessionManager.startNew();
        sessionManager.addTranscript("frontend react components");
        sessionManager.end();

        List<SessionManager.SessionSummary> results = sessionManager.search("microservices");
        assertEquals(1, results.size());
    }

    @Test
    @DisplayName("Search with empty query returns all sessions")
    void search_emptyQuery_returnsAll() {
        sessionManager.startNew();
        sessionManager.end();
        sessionManager.startNew();
        sessionManager.end();

        List<SessionManager.SessionSummary> results = sessionManager.search("");
        assertEquals(2, results.size());
    }

    // ── Helper ───────────────────────────────────────────────────────

    private List<Path> listSessionFiles() {
        try {
            return Files.list(tempDir)
                    .filter(p -> p.getFileName().toString().endsWith(".json"))
                    .toList();
        } catch (IOException e) {
            return List.of();
        }
    }
}
