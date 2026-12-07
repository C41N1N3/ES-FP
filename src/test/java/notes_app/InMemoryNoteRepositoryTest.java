package notes_app;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InMemoryNoteRepositoryTest {

    private InMemoryNoteRepository repository;

    @BeforeEach
    void setUp() {
        repository = new InMemoryNoteRepository();
    }

    @Test
    void testSaveAssignsSequentialIdsAndStoresNote() {
        Note first = repository.save(new Note("First", "Content 1"));
        Note second = repository.save(new Note("Second", "Content 2"));

        assertEquals(1L, first.getId());
        assertEquals(2L, second.getId());
        assertEquals(2, repository.count());
        assertNotNull(repository.findById(1L));
    }

    @Test
    void testSaveNullThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> repository.save(null));
    }

    @Test
    void testNullIdOperationsAreSafe() {
        assertNull(repository.findById(null));
        assertFalse(repository.deleteById(null));
    }

    @Test
    void testDeleteAndClearResetState() {
        Note saved = repository.save(new Note("Title", "Content"));
        assertTrue(repository.deleteById(saved.getId()));
        assertEquals(0, repository.count());

        repository.save(new Note("Another", "Content"));
        repository.clear();
        assertEquals(0, repository.count());

        Note afterClear = repository.save(new Note("Fresh", "Content"));
        assertEquals(1L, afterClear.getId());
    }
}
