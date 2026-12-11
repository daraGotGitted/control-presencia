package software.ulpgc;

import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;

import java.lang.reflect.Type;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.Map;

public class ScheduleDeserializer implements JsonDeserializer<Schedule> {

    @Override
    public Schedule deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context)
            throws JsonParseException {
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
                deserializeObjectRanges(schedule, day, value.getAsJsonObject());
            } else if (value.isJsonArray()) {
                deserializeArrayRanges(schedule, day, value.getAsJsonArray());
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

    private void deserializeObjectRanges(Schedule schedule, DayOfWeek day, JsonObject rangeObj) {
        addRangeIfValid(schedule, day, rangeObj, "start", "end");
        addRangeIfValid(schedule, day, rangeObj, "start2", "end2");
    }

    private void deserializeArrayRanges(Schedule schedule, DayOfWeek day, JsonArray array) {
        for (JsonElement element : array) {
            if (element != null && element.isJsonObject()) {
                addRangeIfValid(schedule, day, element.getAsJsonObject(), "start", "end");
            }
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
}