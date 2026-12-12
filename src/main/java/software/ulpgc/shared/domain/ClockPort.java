package software.ulpgc.shared.domain;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;

public interface ClockPort {
    LocalDate today();
    LocalTime now();
    long epochSecond();
    Instant instant();
}