package notes_app;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Represents a note in the application.
 */
public class Note {
    private final Clock clock;
    private Long id;
    private String title;
    private String content;
    private LocalDateTime createdOn;
    private LocalDateTime updatedOn;
    private List<String> tags = new ArrayList<>();
    private boolean pinned;

    /**
     * Default constructor.
     */
    public Note() {
        this(Clock.systemDefaultZone());
    }

    /**
     * Constructor with custom clock (useful for deterministic testing).
     *
     * @param clock the clock used for timestamps
     */
    public Note(Clock clock) {
        this.clock = Objects.requireNonNull(clock, "Clock cannot be null");
        LocalDateTime now = LocalDateTime.now(this.clock);
        this.createdOn = now;
        this.updatedOn = now;
    }

    /**
     * Constructor with title and content.
     * 
     * @param title the note title
     * @param content the note content
     */
    public Note(String title, String content) {
        this(title, content, Clock.systemDefaultZone());
    }

    /**
     * Constructor with title, content, and custom clock.
     *
     * @param title the note title
     * @param content the note content
     * @param clock the clock used for timestamps
     */
    public Note(String title, String content, Clock clock) {
        this(clock);
        this.title = title;
        this.content = content;
    }

    /**
     * Constructor with all fields.
     * 
     * @param id the note id
     * @param title the note title
     * @param content the note content
     * @param createdOn the creation timestamp
     * @param updatedOn the last update timestamp
     */
    public Note(Long id, String title, String content, LocalDateTime createdOn, LocalDateTime updatedOn) {
        this.clock = Clock.systemDefaultZone();
        this.id = id;
        this.title = title;
        this.content = content;
        this.createdOn = createdOn;
        this.updatedOn = updatedOn;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
        touch();
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
        touch();
    }

    public List<String> getTags() {
        return List.copyOf(tags);
    }

    /**
     * Replaces the tags. Tags are trimmed, lower-cased, de-duplicated; blanks are dropped.
     *
     * @param newTags the new tags (null clears the tags)
     */
    public void setTags(List<String> newTags) {
        List<String> cleaned = new ArrayList<>();
        if (newTags != null) {
            for (String tag : newTags) {
                if (tag == null || tag.isBlank()) {
                    continue;
                }
                String normalized = tag.trim().toLowerCase(java.util.Locale.ROOT);
                if (!cleaned.contains(normalized)) {
                    cleaned.add(normalized);
                }
            }
        }
        this.tags = cleaned;
        touch();
    }

    public boolean isPinned() {
        return pinned;
    }

    public void setPinned(boolean pinned) {
        this.pinned = pinned;
    }

    private void touch() {
        this.updatedOn = LocalDateTime.now(clock);
    }

    public LocalDateTime getCreatedOn() {
        return createdOn;
    }

    public void setCreatedOn(LocalDateTime createdOn) {
        this.createdOn = createdOn;
    }

    public LocalDateTime getUpdatedOn() {
        return updatedOn;
    }

    public void setUpdatedOn(LocalDateTime updatedOn) {
        this.updatedOn = updatedOn;
    }

    @Override
    public String toString() {
        return "Note{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", content='" + content + '\'' +
                ", createdOn=" + createdOn +
                ", updatedOn=" + updatedOn +
                ", tags=" + tags +
                ", pinned=" + pinned +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Note note = (Note) o;
        if (id == null || note.id == null) return false;
        return Objects.equals(id, note.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
