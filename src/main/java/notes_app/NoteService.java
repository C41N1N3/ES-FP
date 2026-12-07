package notes_app;

import java.time.Clock;
import java.util.Collections;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Service class for managing notes with basic CRUD operations.
 */
public class NoteService {
    private final NoteRepository repository;
    private final Clock clock;

    /**
     * Default constructor using in-memory storage and system default clock.
     */
    public NoteService() {
        this(new InMemoryNoteRepository(), Clock.systemDefaultZone());
    }

    /**
     * Constructor with custom clock (useful for deterministic testing).
     *
     * @param clock the clock used for note timestamps
     */
    public NoteService(Clock clock) {
        this(new InMemoryNoteRepository(), clock);
    }

    /**
     * Constructor with injectable repository and clock.
     *
     * @param repository the storage repository for notes
     * @param clock the clock used for note timestamps
     */
    public NoteService(NoteRepository repository, Clock clock) {
        this.repository = Objects.requireNonNull(repository, "Repository cannot be null");
        this.clock = Objects.requireNonNull(clock, "Clock cannot be null");
    }

    /**
     * Adds a new note to the system.
     *
     * @param title the note title
     * @param content the note content
     * @return the created note with generated id
     */
    public Note addNote(String title, String content) {
        if (isBlank(title)) {
            throw new IllegalArgumentException("Title cannot be null or empty");
        }
        if (content == null) {
            throw new IllegalArgumentException("Content cannot be null");
        }

        Note note = new Note(title.trim(), content, clock);
        return repository.save(note);
    }

    /**
     * Updates an existing note.
     *
     * @param id the note id
     * @param title the new title (can be null or blank to keep existing)
     * @param content the new content (can be null to keep existing)
     * @return the updated note
     * @throws IllegalArgumentException if id is null or note with given id doesn't exist
     */
    public Note updateNote(Long id, String title, String content) {
        if (id == null) {
            throw new IllegalArgumentException("Note id cannot be null");
        }
        Note note = repository.findById(id);
        if (note == null) {
            throw new IllegalArgumentException("Note with id " + id + " not found");
        }

        if (!isBlank(title)) {
            note.setTitle(title.trim());
        }
        if (content != null) {
            note.setContent(content);
        }

        return repository.save(note);
    }

    /**
     * Updates a note including its tags and pinned flag.
     *
     * @param id the note id
     * @param title new title (blank keeps existing)
     * @param content new content (null keeps existing)
     * @param tags new tags (null keeps existing)
     * @param pinned new pinned flag (null keeps existing)
     * @return the updated note
     */
    public Note updateNote(Long id, String title, String content, List<String> tags, Boolean pinned) {
        Note note = updateNote(id, title, content);
        if (tags != null) {
            note.setTags(tags);
        }
        if (pinned != null) {
            note.setPinned(pinned);
        }
        return repository.save(note);
    }

    /**
     * Adds a note with tags.
     *
     * @param title the title
     * @param content the content
     * @param tags the tags
     * @return the created note
     */
    public Note addNote(String title, String content, List<String> tags) {
        Note note = addNote(title, content);
        note.setTags(tags);
        return repository.save(note);
    }

    /**
     * Toggles the pinned flag of a note.
     *
     * @param id the note id
     * @return the updated note
     */
    public Note togglePin(Long id) {
        Note note = findNoteById(id);
        if (note == null) {
            throw new IllegalArgumentException("Note with id " + id + " not found");
        }
        note.setPinned(!note.isPinned());
        return repository.save(note);
    }

    /**
     * Full-text search over title, content and tags (case-insensitive).
     *
     * @param query the search text
     * @return matching notes, empty for a blank query
     */
    public List<Note> searchNotes(String query) {
        if (isBlank(query)) {
            return Collections.emptyList();
        }
        String q = query.trim().toLowerCase(Locale.ROOT);
        List<Note> result = new ArrayList<>();
        for (Note note : repository.findAll()) {
            if (matchesTitle(note, q)
                    || (note.getContent() != null && note.getContent().toLowerCase(Locale.ROOT).contains(q))
                    || note.getTags().stream().anyMatch(t -> t.contains(q))) {
                result.add(note);
            }
        }
        return result;
    }

    /**
     * Deletes a note by id.
     *
     * @param id the note id
     * @return true if note was deleted, false if id is null or note didn't exist
     */
    public boolean deleteNote(Long id) {
        return repository.deleteById(id);
    }

    /**
     * Finds a note by id.
     *
     * @param id the note id
     * @return the note if found, null otherwise
     */
    public Note findNoteById(Long id) {
        return repository.findById(id);
    }

    /**
     * Finds notes by title (case-insensitive partial match).
     *
     * @param title the title to search for
     * @return list of matching notes
     */
    public List<Note> findNotesByTitle(String title) {
        if (isBlank(title)) {
            return Collections.emptyList();
        }

        String searchTitle = title.trim().toLowerCase(Locale.ROOT);
        return repository.findAll().stream()
                .filter(note -> matchesTitle(note, searchTitle))
                .collect(Collectors.toList());
    }

    /**
     * Gets all notes.
     *
     * @return list of all notes
     */
    public List<Note> getAllNotes() {
        return repository.findAll();
    }

    /**
     * Gets the total number of notes.
     *
     * @return the count of notes
     */
    public int getNoteCount() {
        return repository.count();
    }

    /**
     * Clears all notes (useful for testing).
     */
    public void clearAllNotes() {
        repository.clear();
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private static boolean matchesTitle(Note note, String normalizedSearchTitle) {
        String noteTitle = note.getTitle();
        return noteTitle != null && noteTitle.toLowerCase(Locale.ROOT).contains(normalizedSearchTitle);
    }
}
