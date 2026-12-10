package software.ulpgc;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializer;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.EnumMap;
import java.util.Map;

public final class ScheduleSerializer {
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ISO_LOCAL_TIME;

    private static final JsonSerializer<LocalTime> LOCAL_TIME_SERIALIZER =
            (src, typeOfSrc, context) ->
                    src == null ? null : new JsonPrimitive(src.format(TIME_FORMATTER));

    private static final Gson GSON = new GsonBuilder()
            .registerTypeAdapter(LocalTime.class, LOCAL_TIME_SERIALIZER)
            .setPrettyPrinting() // quítalo si prefieres JSON en una sola línea
            .create();

    private ScheduleSerializer() {
    }

    public static String toJson(Schedule schedule) {
        if (schedule == null) {
            throw new IllegalArgumentException("Schedule must not be null");
        }
        Map<DayOfWeek, TimeRange> entries = extractEntries(schedule);
        return GSON.toJson(entries);
    }

    private static Map<DayOfWeek, TimeRange> extractEntries(Schedule schedule) {
        Map<DayOfWeek, TimeRange> map = new EnumMap<>(DayOfWeek.class);
        for (DayOfWeek day : DayOfWeek.values()) {
            TimeRange range = schedule.get(day);
            if (range != null) {
                map.put(day, range);
            }
        }
        return map;
    }
}
