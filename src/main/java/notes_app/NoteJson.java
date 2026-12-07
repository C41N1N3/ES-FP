package notes_app;

import java.util.LinkedHashMap;
import java.util.Map;

/** Converts a {@link Note} to a JSON-friendly map. */
final class NoteJson {
    private NoteJson() {
    }

    static Map<String, Object> toMap(Note n) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", n.getId());
        m.put("title", n.getTitle());
        m.put("content", n.getContent());
        m.put("tags", n.getTags());
        m.put("pinned", n.isPinned());
        m.put("createdOn", n.getCreatedOn().toString());
        m.put("updatedOn", n.getUpdatedOn().toString());
        return m;
    }
}
