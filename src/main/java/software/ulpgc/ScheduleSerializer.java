package software.ulpgc;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializer;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public final class ScheduleSerializer {
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ISO_LOCAL_TIME;

    private static final JsonSerializer<LocalTime> LOCAL_TIME_SERIALIZER =
            (src, typeOfSrc, context) ->
                    src == null ? null : new JsonPrimitive(src.format(TIME_FORMATTER));

    private static final Gson GSON = new GsonBuilder()
            .registerTypeAdapter(LocalTime.class, LOCAL_TIME_SERIALIZER)
            .setPrettyPrinting()
            .create();

    private ScheduleSerializer() {
    }

    public static String toJson(Schedule schedule) {
        if (schedule == null) {
            throw new IllegalArgumentException("Schedule must not be null");
        }

        JsonObject root = new JsonObject();
        for (DayOfWeek day : DayOfWeek.values()) {
            List<TimeRange> ranges = schedule.getRanges(day);
            if (ranges == null || ranges.isEmpty()) {
                continue;
            }

            if (ranges.size() == 1) {
                root.add(day.name(), toRangeObject(ranges.get(0)));
            } else {
                JsonArray arr = new JsonArray();
                for (TimeRange range : ranges) {
                    arr.add(toRangeObject(range));
                }
                root.add(day.name(), arr);
            }
        }

        return GSON.toJson(root);
    }

    private static JsonObject toRangeObject(TimeRange range) {
        JsonObject obj = new JsonObject();
        obj.addProperty("start", range.start().format(TIME_FORMATTER));
        obj.addProperty("end", range.end().format(TIME_FORMATTER));
        return obj;
    }
}