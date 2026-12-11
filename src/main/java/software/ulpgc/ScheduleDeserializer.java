package software.ulpgc;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;

import java.lang.reflect.Type;
import java.time.DayOfWeek;
import java.time.LocalTime;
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
            if (!entry.getValue().isJsonObject()) {
                continue;
            }
            DayOfWeek day = DayOfWeek.valueOf(entry.getKey().toUpperCase());
            JsonObject rangeObj = entry.getValue().getAsJsonObject();

            LocalTime start = LocalTime.parse(rangeObj.get("start").getAsString());
            LocalTime end = LocalTime.parse(rangeObj.get("end").getAsString());

            schedule.add(day, new TimeRange(start, end));
        }
        return schedule;
    }
}