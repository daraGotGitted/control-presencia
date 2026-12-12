package software.ulpgc.schedule.infrastructure.out.serialization;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializer;
import software.ulpgc.schedule.domain.Schedule;
import software.ulpgc.schedule.domain.TimeRange;

import java.lang.reflect.Type;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;

public class ScheduleJsonCodec {
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ISO_LOCAL_TIME;

    private final Gson deserializingGson;
    private final Gson serializingGson;

    public ScheduleJsonCodec() {
        JsonDeserializer<Schedule> scheduleDeserializer = (json, typeOfT, context) -> deserializeSchedule(json);
        JsonSerializer<LocalTime> localTimeSerializer = (src, typeOfSrc, context) ->
                src == null ? null : new JsonPrimitive(src.format(TIME_FORMATTER));

        this.deserializingGson = new GsonBuilder()
                .registerTypeAdapter(Schedule.class, scheduleDeserializer)
                .create();

        this.serializingGson = new GsonBuilder()
                .registerTypeAdapter(LocalTime.class, localTimeSerializer)
                .setPrettyPrinting()
                .create();
    }

    public Schedule fromJson(String json) {
        if (json == null || json.isBlank()) {
            return new Schedule();
        }
        return deserializingGson.fromJson(json, Schedule.class);
    }

    public String toJson(Schedule schedule) {
        if (schedule == null) {
            throw new IllegalArgumentException("Schedule must not be null");
        }

        JsonObject root = new JsonObject();
        for (DayOfWeek day : DayOfWeek.values()) {
            List<TimeRange> ranges = schedule.getRanges(day);
            if (ranges.isEmpty()) {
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
        return serializingGson.toJson(root);
    }

    private Schedule deserializeSchedule(JsonElement json) {
        Schedule schedule = new Schedule();
        if (json == null || !json.isJsonObject()) {
            return schedule;
        }

        JsonObject root = json.getAsJsonObject();
        for (Map.Entry<String, JsonElement> entry : root.entrySet()) {
            DayOfWeek day = parseDayOfWeek(entry.getKey());
            if (day == null) {
                continue;
            }

            JsonElement value = entry.getValue();
            if (value == null || value.isJsonNull()) {
                continue;
            }

            if (value.isJsonObject()) {
                JsonObject rangeObj = value.getAsJsonObject();
                addRangeIfValid(schedule, day, rangeObj, "start", "end");
                addRangeIfValid(schedule, day, rangeObj, "start2", "end2");
            } else if (value.isJsonArray()) {
                for (JsonElement element : value.getAsJsonArray()) {
                    if (element != null && element.isJsonObject()) {
                        addRangeIfValid(schedule, day, element.getAsJsonObject(), "start", "end");
                    }
                }
            }
        }
        return schedule;
    }

    private DayOfWeek parseDayOfWeek(String key) {
        if (key == null) {
            return null;
        }
        try {
            return DayOfWeek.valueOf(key.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private void addRangeIfValid(
            Schedule schedule,
            DayOfWeek day,
            JsonObject obj,
            String startKey,
            String endKey
    ) {
        if (!obj.has(startKey) || !obj.has(endKey)) {
            return;
        }

        JsonElement startEl = obj.get(startKey);
        JsonElement endEl = obj.get(endKey);
        if (startEl == null || endEl == null || startEl.isJsonNull() || endEl.isJsonNull()) {
            return;
        }

        String startStr = startEl.getAsString().trim();
        String endStr = endEl.getAsString().trim();
        if (startStr.isEmpty() || endStr.isEmpty()) {
            return;
        }

        try {
            LocalTime start = LocalTime.parse(startStr);
            LocalTime end = LocalTime.parse(endStr);
            schedule.add(day, new TimeRange(start, end));
        } catch (DateTimeParseException e) {
            throw new JsonParseException("Invalid time format in schedule for " + day, e);
        }
    }

    private JsonObject toRangeObject(TimeRange range) {
        JsonObject obj = new JsonObject();
        obj.addProperty("start", range.start().format(TIME_FORMATTER));
        obj.addProperty("end", range.end().format(TIME_FORMATTER));
        return obj;
    }
}