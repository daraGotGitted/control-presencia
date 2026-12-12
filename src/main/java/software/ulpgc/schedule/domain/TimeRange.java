package software.ulpgc.schedule.domain;

import java.time.LocalTime;

public record TimeRange(LocalTime start, LocalTime end) {
}