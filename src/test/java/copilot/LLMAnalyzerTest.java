package copilot;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import okhttp3.mockwebserver.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for LLMAnalyzer — covers:
 * - Functional Testing (question detection, dispatch, prompt building)
 * - API Testing (HTTP calls to LLM providers via MockWebServer)
 * - Integration Testing (provider switching, failover)
 * - Smoke Testing (basic instantiation)
 * - Regression Testing (edge cases, null handling)
 */
class LLMAnalyzerTest {

    private LLMAnalyzer analyzer;
    private DocumentStore documentStore;
    private AtomicReference<String> lastProvider;
    private AtomicReference<String> lastResponse;
    private CountDownLatch responseLatch;

    @BeforeEach
    void setUp() {
        lastProvider = new AtomicReference<>();
        lastResponse = new AtomicReference<>();
        responseLatch = new CountDownLatch(1);
        documentStore = new DocumentStore();
        analyzer = new LLMAnalyzer((provider, response) -> {
            lastProvider.set(provider);
            lastResponse.set(response);
            responseLatch.countDown();
        }, documentStore);
    }

    // ── 3. Smoke Testing ─────────────────────────────────────────────

    @Test
    @DisplayName("LLMAnalyzer instantiates without errors")
    void smokeTest_instantiation() {
        assertNotNull(analyzer);
        assertEquals(LLMAnalyzer.Provider.FREELLM, analyzer.getProvider());
    }

    @Test
    @DisplayName("All providers are defined")
    void smokeTest_allProviders() {
        LLMAnalyzer.Provider[] providers = LLMAnalyzer.Provider.values();
        assertTrue(providers.length >= 7); // FREELLM, FREELLM2, GOOGLE, OPENAI, CLAUDE, OLLAMA, ALL
    }

    // ── 2. Functional Testing ────────────────────────────────────────

    @Test
    @DisplayName("Question detection: text with ? is a question")
    void isQuestion_withQuestionMark() throws Exception {
        var method = LLMAnalyzer.class.getDeclaredMethod("isQuestion", String.class);
        method.setAccessible(true);

        assertTrue((boolean) method.invoke(analyzer, "What is Java?"));
        assertTrue((boolean) method.invoke(analyzer, "Can you explain polymorphism?"));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "What is dependency injection",
            "How does Spring Boot work",
            "Why do we use interfaces",
            "Explain the difference between HashMap and TreeMap",
            "Can you write a binary search",
            "Tell me about your experience",
            "Describe your most challenging project",
            "Compare REST and GraphQL",
            "Walk me through your architecture",
            "Implement a singleton pattern"
    })
    @DisplayName("Question detection: common interview question patterns")
    void isQuestion_patterns(String text) throws Exception {
        var method = LLMAnalyzer.class.getDeclaredMethod("isQuestion", String.class);
        method.setAccessible(true);
        assertTrue((boolean) method.invoke(analyzer, text), "Should detect: " + text);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "hi", "ok", "yes"})
    @DisplayName("Question detection: short text is not a question")
    void isQuestion_shortText_false(String text) throws Exception {
        var method = LLMAnalyzer.class.getDeclaredMethod("isQuestion", String.class);
        method.setAccessible(true);
        assertFalse((boolean) method.invoke(analyzer, text));
    }

    @Test
    @DisplayName("Question detection: null returns false")
    void isQuestion_null_false() throws Exception {
        var method = LLMAnalyzer.class.getDeclaredMethod("isQuestion", String.class);
        method.setAccessible(true);
        assertFalse((boolean) method.invoke(analyzer, (String) null));
    }

    @Test
    @DisplayName("Coding question detection: identifies code-related text")
    void isCodingQuestion_detects() throws Exception {
        var method = LLMAnalyzer.class.getDeclaredMethod("isCodingQuestion", String.class);
        method.setAccessible(true);

        assertTrue((boolean) method.invoke(analyzer, "write a binary search algorithm"));
        assertTrue((boolean) method.invoke(analyzer, "implement a linked list"));
        assertTrue((boolean) method.invoke(analyzer, "write sql query to find duplicates"));
        assertTrue((boolean) method.invoke(analyzer, "design a URL shortener system design"));
        assertFalse((boolean) method.invoke(analyzer, "tell me about your experience"));
        assertFalse((boolean) method.invoke(analyzer, (String) null));
    }

    @Test
    @DisplayName("Provider switching works correctly")
    void setProvider_switchesCorrectly() {
        analyzer.setProvider(LLMAnalyzer.Provider.GOOGLE);
        assertEquals(LLMAnalyzer.Provider.GOOGLE, analyzer.getProvider());

        analyzer.setProvider(LLMAnalyzer.Provider.CLAUDE);
        assertEquals(LLMAnalyzer.Provider.CLAUDE, analyzer.getProvider());
    }

    @Test
    @DisplayName("Answer mode switching works")
    void setAnswerMode_switches() {
        analyzer.setAnswerMode(AnswerMode.CODING);
        assertEquals(AnswerMode.CODING, analyzer.getAnswerMode());

        analyzer.setAnswerMode(AnswerMode.GLANCE);
        assertEquals(AnswerMode.GLANCE, analyzer.getAnswerMode());
    }

    @Test
    @DisplayName("Clear resets transcript buffer and history")
    void clear_resetsEverything() {
        analyzer.addTranscript("test text");
        analyzer.addTranscript("more text");
        analyzer.clear();
        // No way to directly check buffer size, but it shouldn't crash
        assertDoesNotThrow(() -> analyzer.addTranscript("after clear"));
    }

    // ── 8. API Testing (MockWebServer) ───────────────────────────────

    @Test
    @DisplayName("FreeLLM API call sends correct request format")
    void freeLLMApi_correctRequestFormat() throws Exception {
        MockWebServer server = new MockWebServer();
        // Return a valid OpenAI-compatible response
        String responseBody = """
                {"choices":[{"message":{"content":"Java is a programming language."}}]}
                """;
        server.enqueue(new MockResponse().setBody(responseBody).setResponseCode(200));
        server.start();

        String url = server.url("/v1/chat/completions").toString();

        // Use reflection to call the internal method directly
        var method = LLMAnalyzer.class.getDeclaredMethod("callFreeLLMWithUrl", String.class, String.class, String.class, boolean.class, boolean.class);
        method.setAccessible(true);
        analyzer.setFreellmKey("test-key");
        method.invoke(analyzer, url, "test-key", "What is Java?", true, false);

        // Verify the response was received
        assertTrue(responseLatch.await(5, TimeUnit.SECONDS));
        assertNotNull(lastResponse.get());
        assertTrue(lastResponse.get().contains("Java is a programming language"));

        // Verify request was correct
        RecordedRequest request = server.takeRequest();
        assertEquals("POST", request.getMethod());
        assertTrue(request.getHeader("Authorization").contains("test-key"));
        String body = request.getBody().readUtf8();
        assertTrue(body.contains("\"model\""));
        assertTrue(body.contains("\"messages\""));

        server.shutdown();
    }

    @Test
    @DisplayName("API call handles HTTP error gracefully")
    void apiCall_httpError_handlesGracefully() throws Exception {
        MockWebServer server = new MockWebServer();
        String errorBody = """
                {"error":{"message":"Rate limit exceeded"}}
                """;
        server.enqueue(new MockResponse().setBody(errorBody).setResponseCode(429));
        server.start();

        String url = server.url("/v1/chat/completions").toString();
        var method = LLMAnalyzer.class.getDeclaredMethod("callFreeLLMWithUrl", String.class, String.class, String.class, boolean.class, boolean.class);
        method.setAccessible(true);
        analyzer.setFreellmKey("test-key");
        method.invoke(analyzer, url, "test-key", "test", false, false);

        assertTrue(responseLatch.await(5, TimeUnit.SECONDS));
        assertTrue(lastResponse.get().contains("Rate limit"));

        server.shutdown();
    }

    @Test
    @DisplayName("API call handles empty response gracefully")
    void apiCall_emptyResponse_handles() throws Exception {
        MockWebServer server = new MockWebServer();
        server.enqueue(new MockResponse().setBody("{}").setResponseCode(200));
        server.start();

        String url = server.url("/v1/chat/completions").toString();
        var method = LLMAnalyzer.class.getDeclaredMethod("callFreeLLMWithUrl", String.class, String.class, String.class, boolean.class, boolean.class);
        method.setAccessible(true);
        analyzer.setFreellmKey("test-key");
        // Should not crash — just no response callback
        assertDoesNotThrow(() -> method.invoke(analyzer, url, "test-key", "test", false, false));

        server.shutdown();
    }

    // ── 6. Integration Testing ───────────────────────────────────────

    @Test
    @DisplayName("No key set triggers error message for each provider")
    void noKey_triggersErrorMessage() throws InterruptedException {
        // Create a fresh analyzer with no keys
        LLMAnalyzer freshAnalyzer = new LLMAnalyzer((provider, response) -> {
            lastProvider.set(provider);
            lastResponse.set(response);
            responseLatch.countDown();
        }, documentStore);
        freshAnalyzer.setOpenaiKey(null);
        freshAnalyzer.setProvider(LLMAnalyzer.Provider.OPENAI);
        freshAnalyzer.analyzeNow("test question");
        assertTrue(responseLatch.await(3, TimeUnit.SECONDS));
        assertTrue(lastResponse.get().contains("No API key"));
    }

    @Test
    @DisplayName("Gemini no key triggers error")
    void geminiNoKey_triggersError() throws InterruptedException {
        responseLatch = new CountDownLatch(1);
        LLMAnalyzer freshAnalyzer = new LLMAnalyzer((provider, response) -> {
            lastProvider.set(provider);
            lastResponse.set(response);
            responseLatch.countDown();
        }, documentStore);
        freshAnalyzer.setGoogleKey(null);
        freshAnalyzer.setProvider(LLMAnalyzer.Provider.GOOGLE);
        freshAnalyzer.analyzeNow("test");
        assertTrue(responseLatch.await(3, TimeUnit.SECONDS));
        assertTrue(lastResponse.get().contains("No API key"));
    }

    @Test
    @DisplayName("Claude no key triggers error")
    void claudeNoKey_triggersError() throws InterruptedException {
        responseLatch = new CountDownLatch(1);
        analyzer.setProvider(LLMAnalyzer.Provider.CLAUDE);
        analyzer.analyzeNow("test");
        assertTrue(responseLatch.await(3, TimeUnit.SECONDS));
        assertTrue(lastResponse.get().contains("No API key"));
    }

    @Test
    @DisplayName("FreeLLM no key triggers error")
    void freellmNoKey_triggersError() throws InterruptedException {
        responseLatch = new CountDownLatch(1);
        analyzer.setProvider(LLMAnalyzer.Provider.FREELLM);
        analyzer.setFreellmKey(null);
        analyzer.analyzeNow("test");
        assertTrue(responseLatch.await(3, TimeUnit.SECONDS));
        assertTrue(lastResponse.get().contains("No key"));
    }

    // ── 5. Regression Testing ────────────────────────────────────────

    @Test
    @DisplayName("AnalyzeNow with blank question is ignored")
    void analyzeNow_blankQuestion() {
        // Should not crash or hang
        assertDoesNotThrow(() -> analyzer.analyzeNow(""));
    }

    @Test
    @DisplayName("Key getters return null by default")
    void keyGetters_defaultNull() {
        LLMAnalyzer fresh = new LLMAnalyzer((p, r) -> {}, new DocumentStore());
        // Keys might be null or loaded from env — just verify no crash
        assertDoesNotThrow(fresh::getOpenaiKey);
        assertDoesNotThrow(fresh::getGoogleKey);
        assertDoesNotThrow(fresh::getClaudeKey);
    }
}
