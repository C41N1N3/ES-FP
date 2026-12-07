package notes_app;

import java.util.List;

/**
 * Main class demonstrating the Notes App functionality.
 */
public class Main {

    public static void main(String[] args) throws java.io.IOException {
        if (args.length > 0 && "demo".equals(args[0])) {
            runDemo(new NoteService());
            return;
        }
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 8080;
        NoteService service = new NoteService(
                new FileNoteRepository(java.nio.file.Path.of("notes.json")), java.time.Clock.systemDefaultZone());
        WebServer server = new WebServer(service, port);
        server.start();
        System.out.println("Notes App berjalan di http://localhost:" + server.getPort()
                + " (data disimpan di notes.json, Ctrl+C untuk berhenti)");
    }

    private static void runDemo(NoteService noteService) {
        System.out.println("=== Notes App Demo ===\n");

        System.out.println("Adding notes...");
        Note note1 = noteService.addNote("Shopping List", "Milk, Bread, Eggs");
        Note note2 = noteService.addNote("Meeting Notes", "Discuss project timeline");
        Note note3 = noteService.addNote("Ideas", "Build a notes app");

        printAddedNotes(List.of(note1, note2, note3));
        printAllNotes(noteService.getAllNotes());
        printSearchResults("note", noteService.findNotesByTitle("note"));

        System.out.println("Updating note 1...");
        Note updatedNote = noteService.updateNote(note1.getId(), "Updated Shopping List", "Milk, Bread, Eggs, Butter");
        System.out.println("Updated note: " + updatedNote + "\n");

        System.out.println("Deleting note 2...");
        boolean deleted = noteService.deleteNote(note2.getId());
        System.out.println("Note deleted: " + deleted + "\n");

        printFinalState(noteService);
    }

    private static void printAddedNotes(List<Note> addedNotes) {
        addedNotes.forEach(note -> System.out.println("Added note: " + note));
        System.out.println();
    }

    private static void printAllNotes(List<Note> notes) {
        System.out.println("All notes:");
        notes.forEach(note -> System.out.println("- " + note.getTitle() + ": " + note.getContent()));
        System.out.println();
    }

    private static void printSearchResults(String query, List<Note> searchResults) {
        System.out.println("Searching for notes with '" + query + "' in title:");
        searchResults.forEach(note -> System.out.println("- " + note.getTitle()));
        System.out.println();
    }

    private static void printFinalState(NoteService noteService) {
        System.out.println("Final notes count: " + noteService.getNoteCount());
        System.out.println("Remaining notes:");
        noteService.getAllNotes().forEach(note ->
            System.out.println("- " + note.getTitle() + " (ID: " + note.getId() + ")"));
    }
}
