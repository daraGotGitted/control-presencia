package software.ulpgc;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashMap;

public class Schedule {
    private final HashMap<DayOfWeek, TimeRange> scheduleMap = new HashMap<>();

    public Schedule() {
    }

    public void add(DayOfWeek day, TimeRange tr) {
        scheduleMap.put(day, tr);
    }

    public TimeRange get(DayOfWeek day) {
        return scheduleMap.get(day);
    }

    public boolean inTime() {
        TimeRange tr = this.get(LocalDate.now().getDayOfWeek());
        return LocalTime.now().isAfter(tr.start()) && LocalTime.now().isBefore(tr.end());
    }
}
