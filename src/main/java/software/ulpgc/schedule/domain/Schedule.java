package software.ulpgc.schedule.domain;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class Schedule {
    private final Map<DayOfWeek, List<TimeRange>> scheduleMap = new EnumMap<>(DayOfWeek.class);

    public Schedule() {
    }

    public void add(DayOfWeek day, TimeRange tr) {
        if (day == null || tr == null) {
            return;
        }
        scheduleMap.computeIfAbsent(day, k -> new ArrayList<>()).add(tr);
    }

    public List<TimeRange> getRanges(DayOfWeek day) {
        if (day == null) {
            return Collections.emptyList();
        }
        List<TimeRange> ranges = scheduleMap.get(day);
        return ranges != null ? List.copyOf(ranges) : Collections.emptyList();
    }

    public TimeRange get(DayOfWeek day) {
        List<TimeRange> ranges = getRanges(day);
        return ranges.isEmpty() ? null : ranges.get(0);
    }

    public boolean inTime() {
        List<TimeRange> ranges = getRanges(LocalDate.now().getDayOfWeek());
        if (ranges.isEmpty()) {
            return false;
        }
        LocalTime now = LocalTime.now();
        for (TimeRange tr : ranges) {
            if (now.isAfter(tr.start()) && now.isBefore(tr.end())) {
                return true;
            }
        }
        return false;
    }
}