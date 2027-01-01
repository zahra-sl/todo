package ir.aut.todo.scenario;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;

class ScenarioClock extends Clock {

    private LocalDate today = LocalDate.EPOCH;

    void moveTo(LocalDate date) {
        today = date;
    }

    @Override
    public ZoneId getZone() {
        return ZoneOffset.UTC;
    }

    @Override
    public Clock withZone(ZoneId zone) {
        return this;
    }

    @Override
    public Instant instant() {
        return today.atStartOfDay().toInstant(ZoneOffset.UTC);
    }
}
