package notes_app;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Thread-safe in-memory implementation of {@link NoteRepository}.
 */
public class InMemoryNoteRepository implements NoteRepository {
    private final Map<Long, Note> notes = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    @Override
    public Note save(Note note) {
        Objects.requireNonNull(note, "Note cannot be null");
        if (note.getId() == null) {
            note.setId(idGenerator.getAndIncrement());
        }
        notes.put(note.getId(), note);
        return note;
    }

    @Override
    public Note findById(Long id) {
        if (id == null) {
            return null;
        }
        return notes.get(id);
    }

    @Override
    public List<Note> findAll() {
        List<Note> all = new ArrayList<>(notes.values());
        all.sort(Comparator.comparing(Note::getId));
        return all;
    }

    @Override
    public boolean deleteById(Long id) {
        if (id == null) {
            return false;
        }
        return notes.remove(id) != null;
    }

    @Override
    public int count() {
        return notes.size();
    }

    @Override
    public void clear() {
        notes.clear();
        idGenerator.set(1);
    }
}
