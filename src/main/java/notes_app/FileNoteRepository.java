package notes_app;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * {@link NoteRepository} that persists notes to a JSON file so data survives restarts.
 * All operations are synchronized; every change is written atomically.
 */
public class FileNoteRepository implements NoteRepository {
    private final Path file;
    private final Map<Long, Note> notes = new TreeMap<>();
    private long nextId = 1;

    public FileNoteRepository(Path file) {
        this.file = file;
        load();
    }

    @Override
    public synchronized Note save(Note note) {
        if (note.getId() == null) {
            note.setId(nextId++);
        }
        notes.put(note.getId(), note);
        nextId = Math.max(nextId, note.getId() + 1);
        flush();
        return note;
    }

    @Override
    public synchronized Note findById(Long id) {
        return id == null ? null : notes.get(id);
    }

    @Override
    public synchronized List<Note> findAll() {
        return new ArrayList<>(notes.values());
    }

    @Override
    public synchronized boolean deleteById(Long id) {
        if (id == null || notes.remove(id) == null) {
            return false;
        }
        flush();
        return true;
    }

    @Override
    public synchronized int count() {
        return notes.size();
    }

    @Override
    public synchronized void clear() {
        notes.clear();
        nextId = 1;
        flush();
    }

    @SuppressWarnings("unchecked")
    private void load() {
        if (!Files.exists(file)) {
            return;
        }
        try {
            String text = Files.readString(file, StandardCharsets.UTF_8);
            if (text.isBlank()) {
                return;
            }
            for (Object o : (List<Object>) Json.parse(text)) {
                Map<String, Object> m = (Map<String, Object>) o;
                Note n = new Note(((Number) m.get("id")).longValue(),
                        (String) m.get("title"), (String) m.get("content"),
                        LocalDateTime.parse((String) m.get("createdOn")),
                        LocalDateTime.parse((String) m.get("updatedOn")));
                n.setTags((List<String>) (List<?>) m.getOrDefault("tags", List.of()));
                n.setUpdatedOn(LocalDateTime.parse((String) m.get("updatedOn")));
                n.setPinned(Boolean.TRUE.equals(m.get("pinned")));
                notes.put(n.getId(), n);
                nextId = Math.max(nextId, n.getId() + 1);
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot read " + file, e);
        }
    }

    private void flush() {
        try {
            Path tmp = file.resolveSibling(file.getFileName() + ".tmp");
            Files.writeString(tmp, Json.write(notes.values().stream().map(NoteJson::toMap).toList()),
                    StandardCharsets.UTF_8);
            Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot write " + file, e);
        }
    }
}
