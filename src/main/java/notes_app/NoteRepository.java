package notes_app;

import java.util.List;

/**
 * Repository abstraction for storing and retrieving {@link Note} entities.
 * Decouples {@link NoteService} business logic from the underlying storage mechanism.
 */
public interface NoteRepository {

    /**
     * Persists a new note and assigns it a unique generated ID.
     *
     * @param note the note to save
     * @return the saved note with its assigned ID
     */
    Note save(Note note);

    /**
     * Finds a note by its ID.
     *
     * @param id the note ID
     * @return the note if found, or {@code null} otherwise
     */
    Note findById(Long id);

    /**
     * Returns all stored notes.
     *
     * @return list of all notes
     */
    List<Note> findAll();

    /**
     * Deletes a note by its ID.
     *
     * @param id the note ID
     * @return {@code true} if a note was removed, {@code false} otherwise
     */
    boolean deleteById(Long id);

    /**
     * Returns the total number of stored notes.
     *
     * @return count of notes
     */
    int count();

    /**
     * Removes all notes and resets storage state.
     */
    void clear();
}
