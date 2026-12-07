package notes_app;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;

/**
 * Deterministic mutable clock for unit tests to avoid flaky Thread.sleep calls.
 */
final class MutableClock extends Clock {
    private Instant currentInstant;
    private final ZoneId zone;

    MutableClock(Instant initialInstant, ZoneId zone) {
        this.currentInstant = initialInstant;
        this.zone = zone;
    }

    static MutableClock startingAt(Instant initialInstant) {
        return new MutableClock(initialInstant, ZoneId.of("UTC"));
    }

    void advanceSeconds(long seconds) {
        this.currentInstant = this.currentInstant.plusSeconds(seconds);
    }

    @Override
    public ZoneId getZone() {
        return zone;
    }

    @Override
    public Clock withZone(ZoneId zone) {
        return new MutableClock(currentInstant, zone);
    }

    @Override
    public Instant instant() {
        return currentInstant;
    }
}
