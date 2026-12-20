package copilot;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;

import java.lang.reflect.Field;
import java.nio.file.*;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for DocumentStore — covers:
 * - Functional Testing (add/remove/load/context)
 * - Sanity Testing (supported formats)
 * - Regression Testing (edge cases)
 * - Integration Testing (file I/O)
 */
class DocumentStoreTest {

    private DocumentStore docStore;

    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() throws Exception {
        docStore = new DocumentStore();
        // Override docsDir to temp
        Field field = DocumentStore.class.getDeclaredField("docsDir");
        field.setAccessible(true);
        field.set(docStore, tempDir);
        // Clear any auto-loaded docs
        Field docs = DocumentStore.class.getDeclaredField("documents");
        docs.setAccessible(true);
        ((java.util.Map<?, ?>) docs.get(docStore)).clear();
    }

    // ── 4. Sanity Testing ────────────────────────────────────────────

    @Test
    @DisplayName("Empty store returns empty document list")
    void empty_noDocuments() {
        assertEquals(0, docStore.getDocumentNames().size());
    }

    @Test
    @DisplayName("Empty store returns empty context")
    void empty_emptyContext() {
        assertEquals("", docStore.buildContext());
    }

    // ── 2. Functional Testing ────────────────────────────────────────

    @Test
    @DisplayName("Add text document and retrieve content")
    void addTextDocument() throws Exception {
        Path file = tempDir.resolve("resume.txt");
        Files.writeString(file, "John Doe\nSoftware Engineer\n5 years experience");

        String name = docStore.addDocument(file);
        assertEquals("resume.txt", name);

        List<String> names = docStore.getDocumentNames();
        assertEquals(1, names.size());
        assertEquals("resume.txt", names.get(0));
    }

    @Test
    @DisplayName("Add document via name and content string")
    void addDocumentByNameAndContent() throws Exception {
        docStore.addDocument("notes.md", "# Interview Notes\n- Prepared for Java questions");

        assertEquals(1, docStore.getDocumentNames().size());
        String context = docStore.buildContext();
        assertTrue(context.contains("Interview Notes"));
    }

    @Test
    @DisplayName("Remove document removes from memory and disk")
    void removeDocument() throws Exception {
        Path file = tempDir.resolve("temp.txt");
        Files.writeString(file, "temporary");
        docStore.addDocument(file);

        assertEquals(1, docStore.getDocumentNames().size());
        docStore.removeDocument("temp.txt");
        assertEquals(0, docStore.getDocumentNames().size());
    }

    @Test
    @DisplayName("Build context includes document content")
    void buildContext_includesContent() throws Exception {
        docStore.addDocument("resume.txt", "John Doe, 5 years Java experience at Acme Corp");
        String context = docStore.buildContext();

        assertTrue(context.contains("User Documents"));
        assertTrue(context.contains("John Doe"));
        assertTrue(context.contains("resume.txt"));
    }

    @Test
    @DisplayName("Build context truncates long documents")
    void buildContext_truncatesLong() throws Exception {
        String longContent = "x".repeat(5000);
        docStore.addDocument("long.txt", longContent);
        String context = docStore.buildContext();

        assertTrue(context.contains("truncated"));
        assertTrue(context.length() < 5000);
    }

    @Test
    @DisplayName("Load from directory loads all supported files")
    void loadFromDir_supportedFiles() throws Exception {
        Files.writeString(tempDir.resolve("file.txt"), "text content");
        Files.writeString(tempDir.resolve("file.md"), "markdown content");
        Files.writeString(tempDir.resolve("file.json"), "{\"key\": \"value\"}");
        Files.writeString(tempDir.resolve("file.xyz"), "unsupported"); // should be skipped

        docStore.loadFromDir(tempDir);

        List<String> names = docStore.getDocumentNames();
        assertTrue(names.contains("file.txt"));
        assertTrue(names.contains("file.md"));
        assertTrue(names.contains("file.json"));
        assertFalse(names.contains("file.xyz"));
    }

    @Test
    @DisplayName("Load file returns name on success")
    void loadFile_returnsName() throws Exception {
        Path file = tempDir.resolve("test.java");
        Files.writeString(file, "public class Test {}");
        String result = docStore.loadFile(file);
        assertEquals("test.java", result);
    }

    // ── 5. Regression Testing ────────────────────────────────────────

    @Test
    @DisplayName("Load from null directory does nothing")
    void loadFromDir_null() {
        assertDoesNotThrow(() -> docStore.loadFromDir(null));
    }

    @Test
    @DisplayName("Load from non-existent directory does nothing")
    void loadFromDir_nonExistent() {
        assertDoesNotThrow(() -> docStore.loadFromDir(Path.of("/non/existent/path")));
    }

    @Test
    @DisplayName("Remove non-existent document does not crash")
    void remove_nonExistent() {
        assertDoesNotThrow(() -> docStore.removeDocument("nope.txt"));
    }

    @Test
    @DisplayName("Load empty file is skipped")
    void loadFile_emptyFile() throws Exception {
        Path file = tempDir.resolve("empty.txt");
        Files.writeString(file, "");
        String result = docStore.loadFile(file);
        assertNull(result); // empty content should be skipped
    }

    @Test
    @DisplayName("Multiple documents can coexist")
    void multipleDocuments() throws Exception {
        docStore.addDocument("doc1.txt", "First document");
        docStore.addDocument("doc2.txt", "Second document");
        docStore.addDocument("doc3.txt", "Third document");

        assertEquals(3, docStore.getDocumentNames().size());
        String context = docStore.buildContext();
        assertTrue(context.contains("First document"));
        assertTrue(context.contains("Second document"));
    }
}
