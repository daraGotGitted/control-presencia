package software.ulpgc;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;

public class Schedule {
    private final HashMap<DayOfWeek, List<TimeRange>> scheduleMap = new HashMap<>();

    public Schedule() {
    }

    public void add(DayOfWeek day, TimeRange tr) {
        if (day == null || tr == null) {
            return;
        }
        scheduleMap.computeIfAbsent(day, k -> new ArrayList<>()).add(tr);
    }

    public List<TimeRange> getRanges(DayOfWeek day) {
        List<TimeRange> ranges = scheduleMap.get(day);
        return ranges != null ? ranges : Collections.emptyList();
    }

    public TimeRange get(DayOfWeek day) {
        List<TimeRange> ranges = scheduleMap.get(day);
        if (ranges == null || ranges.isEmpty()) {
            return null;
        }
        return ranges.get(0);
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