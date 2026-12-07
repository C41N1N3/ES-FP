package notes_app;

import static org.junit.jupiter.api.Assertions.*;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class FeatureTest {

    @Test
    void tagsAreNormalizedAndSearchable() {
        NoteService s = new NoteService();
        s.addNote("Tugas", "kerjakan besok", List.of(" Kuliah ", "kuliah", "", "Penting"));
        assertEquals(List.of("kuliah", "penting"), s.getAllNotes().get(0).getTags());
        assertEquals(1, s.searchNotes("PENTING").size());
        assertEquals(1, s.searchNotes("besok").size());
        assertTrue(s.searchNotes(" ").isEmpty());
    }

    @Test
    void togglePinAndUnknownIdFails() {
        NoteService s = new NoteService();
        Note n = s.addNote("a", "b");
        assertTrue(s.togglePin(n.getId()).isPinned());
        assertFalse(s.togglePin(n.getId()).isPinned());
        assertThrows(IllegalArgumentException.class, () -> s.togglePin(99L));
    }

    @Test
    void findAllIsOrderedById() {
        NoteService s = new NoteService();
        for (int i = 0; i < 30; i++) {
            s.addNote("n" + i, "x");
        }
        List<Note> all = s.getAllNotes();
        for (int i = 1; i < all.size(); i++) {
            assertTrue(all.get(i - 1).getId() < all.get(i).getId());
        }
    }

    @Test
    void jsonRoundTrip() {
        Object parsed = Json.parse(Json.write(Map.of("k", "a\"b\né", "n", 3, "l", List.of(true, false))));
        assertEquals("a\"b\né", ((Map<?, ?>) parsed).get("k"));
        assertThrows(IllegalArgumentException.class, () -> Json.parse("{bad"));
    }

    @Test
    void fileRepositoryPersistsAcrossRestarts(@TempDir Path dir) {
        Path file = dir.resolve("notes.json");
        NoteService s1 = new NoteService(new FileNoteRepository(file), Clock.systemDefaultZone());
        Note n = s1.addNote("Simpan", "isi \"quote\"", List.of("a"));
        s1.togglePin(n.getId());
        NoteService s2 = new NoteService(new FileNoteRepository(file), Clock.systemDefaultZone());
        Note loaded = s2.findNoteById(n.getId());
        assertEquals("isi \"quote\"", loaded.getContent());
        assertTrue(loaded.isPinned());
        assertEquals(List.of("a"), loaded.getTags());
        assertEquals(2L, s2.addNote("lagi", "x").getId());
        assertTrue(s2.deleteNote(1L));
        assertEquals(1, new FileNoteRepository(file).count());
    }

    @Test
    void restApiCrud() throws Exception {
        WebServer server = new WebServer(new NoteService(), 0);
        server.start();
        try {
            HttpClient c = HttpClient.newHttpClient();
            String base = "http://127.0.0.1:" + server.getPort();
            HttpResponse<String> r = c.send(HttpRequest.newBuilder(URI.create(base + "/api/notes"))
                    .POST(HttpRequest.BodyPublishers.ofString("{\"title\":\"T\",\"content\":\"C\",\"tags\":[\"x\"]}"))
                    .build(), HttpResponse.BodyHandlers.ofString());
            assertEquals(201, r.statusCode());
            r = c.send(HttpRequest.newBuilder(URI.create(base + "/api/notes?q=x")).build(),
                    HttpResponse.BodyHandlers.ofString());
            assertTrue(r.body().contains("\"title\":\"T\""));
            r = c.send(HttpRequest.newBuilder(URI.create(base + "/api/notes"))
                    .POST(HttpRequest.BodyPublishers.ofString("{\"title\":\"\"}")).build(),
                    HttpResponse.BodyHandlers.ofString());
            assertEquals(400, r.statusCode());
            r = c.send(HttpRequest.newBuilder(URI.create(base + "/api/notes/1")).DELETE().build(),
                    HttpResponse.BodyHandlers.ofString());
            assertEquals(200, r.statusCode());
            r = c.send(HttpRequest.newBuilder(URI.create(base + "/")).build(), HttpResponse.BodyHandlers.ofString());
            assertTrue(r.body().contains("<title>Notes App</title>"));
        } finally {
            server.stop();
        }
    }
}
