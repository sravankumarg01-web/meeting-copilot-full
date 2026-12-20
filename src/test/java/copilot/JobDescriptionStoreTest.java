package copilot;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;

import java.lang.reflect.Field;
import java.nio.file.*;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for JobDescriptionStore — covers:
 * - Functional Testing (add/remove/extract/match)
 * - Integration Testing (JD + DocumentStore interaction)
 * - Sanity Testing (basic operations)
 * - Regression Testing (edge cases)
 */
class JobDescriptionStoreTest {

    private JobDescriptionStore jdStore;
    private DocumentStore docStore;

    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() throws Exception {
        docStore = new DocumentStore();
        // Override docsDir to empty temp dir so no real docs are loaded
        Field docsField = DocumentStore.class.getDeclaredField("docsDir");
        docsField.setAccessible(true);
        docsField.set(docStore, tempDir.resolve("docs"));
        java.nio.file.Files.createDirectories(tempDir.resolve("docs"));
        // Clear any auto-loaded documents
        Field documentsField = DocumentStore.class.getDeclaredField("documents");
        documentsField.setAccessible(true);
        ((java.util.Map<?, ?>) documentsField.get(docStore)).clear();

        jdStore = new JobDescriptionStore(docStore);
        // Override jdDir
        Field field = JobDescriptionStore.class.getDeclaredField("jdDir");
        field.setAccessible(true);
        field.set(jdStore, tempDir);
    }

    // ── 4. Sanity Testing ────────────────────────────────────────────

    @Test
    @DisplayName("Empty store has no names")
    void empty_noNames() {
        assertEquals(0, jdStore.getNames().size());
    }

    @Test
    @DisplayName("Build context returns empty for no JDs")
    void buildContext_empty() {
        assertEquals("", jdStore.buildContext());
    }

    // ── 2. Functional Testing ────────────────────────────────────────

    @Test
    @DisplayName("Add JD by name and content")
    void addJD_byNameAndContent() throws Exception {
        jdStore.addJobDescription("test-jd.txt", "Looking for a Java developer with Spring Boot experience");

        List<String> names = jdStore.getNames();
        assertEquals(1, names.size());
        assertEquals("test-jd.txt", names.get(0));
        assertTrue(jdStore.getContent("test-jd.txt").contains("Java developer"));
    }

    @Test
    @DisplayName("Remove JD removes from store and disk")
    void removeJD_removesCompletely() throws Exception {
        jdStore.addJobDescription("to-remove.txt", "content");
        assertEquals(1, jdStore.getNames().size());

        jdStore.removeJobDescription("to-remove.txt");
        assertEquals(0, jdStore.getNames().size());
        assertFalse(Files.exists(tempDir.resolve("to-remove.txt")));
    }

    @Test
    @DisplayName("Extract requirements finds skills")
    void extractRequirements_findsSkills() {
        String jd = """
                We are looking for a Senior Java Developer with 5+ years experience.
                Required: Java, Spring Boot, Microservices, AWS, Docker, Kubernetes.
                Nice to have: React, Python, CI/CD, Kafka.
                """;

        String result = jdStore.extractRequirements(jd);

        assertTrue(result.contains("java"));
        assertTrue(result.contains("spring boot"));
        assertTrue(result.contains("docker"));
        assertTrue(result.contains("kubernetes"));
        assertTrue(result.contains("aws"));
        assertTrue(result.contains("Senior/Lead"));
        assertTrue(result.contains("5+ years"));
    }

    @Test
    @DisplayName("Extract requirements detects junior level")
    void extractRequirements_juniorLevel() {
        String jd = "Junior developer position with entry level requirements. Java and SQL.";
        String result = jdStore.extractRequirements(jd);
        assertTrue(result.contains("Junior/Entry"));
    }

    @Test
    @DisplayName("Extract requirements detects mid level")
    void extractRequirements_midLevel() {
        String jd = "Looking for a mid-level developer with intermediate Java skills.";
        String result = jdStore.extractRequirements(jd);
        assertTrue(result.contains("Mid-level"));
    }

    @Test
    @DisplayName("Extract requirements handles empty input")
    void extractRequirements_emptyInput() {
        assertEquals("", jdStore.extractRequirements(""));
        assertEquals("", jdStore.extractRequirements(null));
    }

    @Test
    @DisplayName("Build context includes JD content")
    void buildContext_includesContent() throws Exception {
        jdStore.addJobDescription("my-jd.txt", "Full stack developer needed");
        String context = jdStore.buildContext();

        assertTrue(context.contains("Active Job Description"));
        assertTrue(context.contains("Full stack developer needed"));
    }

    @Test
    @DisplayName("Build context truncates long JDs")
    void buildContext_truncatesLong() throws Exception {
        String longContent = "x".repeat(2000);
        jdStore.addJobDescription("long.txt", longContent);
        String context = jdStore.buildContext();

        assertTrue(context.contains("..."));
        assertTrue(context.length() < 2000);
    }

    // ── 6. Integration Testing (JD + Resume matching) ────────────────

    @Test
    @DisplayName("Match against resume with no resume returns message")
    void matchResume_noResume() throws Exception {
        jdStore.addJobDescription("jd.txt", "Java Spring developer");
        String result = jdStore.matchAgainstResume("jd.txt");
        assertTrue(result.contains("No resume loaded"));
    }

    @Test
    @DisplayName("Match against resume with no JD content returns message")
    void matchResume_noJD() {
        String result = jdStore.matchAgainstResume("nonexistent.txt");
        assertTrue(result.contains("No job description content"));
    }

    // ── 5. Regression Testing ────────────────────────────────────────

    @Test
    @DisplayName("Get content for non-existent JD returns empty string")
    void getContent_nonExistent() {
        assertEquals("", jdStore.getContent("nope.txt"));
    }

    @Test
    @DisplayName("Remove non-existent JD does not crash")
    void remove_nonExistent() {
        assertDoesNotThrow(() -> jdStore.removeJobDescription("nope.txt"));
    }

    @Test
    @DisplayName("Multiple JDs can coexist")
    void multipleJDs() throws Exception {
        jdStore.addJobDescription("jd1.txt", "Java developer");
        jdStore.addJobDescription("jd2.txt", "Python developer");
        jdStore.addJobDescription("jd3.txt", "Full stack");

        assertEquals(3, jdStore.getNames().size());
    }
}
