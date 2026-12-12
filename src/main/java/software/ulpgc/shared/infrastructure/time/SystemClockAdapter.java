package software.ulpgc.shared.infrastructure.time;

import software.ulpgc.shared.domain.ClockPort;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;

public class SystemClockAdapter implements ClockPort {
    private final ZoneId zoneId;

    public SystemClockAdapter(ZoneId zoneId) {
        this.zoneId = zoneId;
    }

    @Override
    public LocalDate today() {
        return LocalDate.now(zoneId);
    }

    @Override
    public LocalTime now() {
        return LocalTime.now(zoneId);
    }

    @Override
    public long epochSecond() {
        return Instant.now().getEpochSecond();
    }

    @Override
    public Instant instant() {
        return Instant.now();
    }
}