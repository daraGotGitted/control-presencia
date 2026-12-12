package software.ulpgc.user.infrastructure.in.web;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;
import software.ulpgc.schedule.domain.Schedule;
import software.ulpgc.schedule.infrastructure.out.serialization.ScheduleJsonCodec;
import software.ulpgc.user.application.CreateUserUseCase;
import software.ulpgc.user.application.GetUserScheduleUseCase;
import software.ulpgc.user.application.GetUserUseCase;
import software.ulpgc.user.domain.User;

import java.util.Optional;

public class UserController {
    private final GetUserUseCase getUserUseCase;
    private final CreateUserUseCase createUserUseCase;
    private final GetUserScheduleUseCase getUserScheduleUseCase;
    private final ScheduleJsonCodec scheduleCodec;
    private final Gson plainGson = new Gson();
    private final Gson prettyGson = new GsonBuilder().setPrettyPrinting().create();

    public UserController(
            GetUserUseCase getUserUseCase,
            CreateUserUseCase createUserUseCase,
            GetUserScheduleUseCase getUserScheduleUseCase,
            ScheduleJsonCodec scheduleCodec
    ) {
        this.getUserUseCase = getUserUseCase;
        this.createUserUseCase = createUserUseCase;
        this.getUserScheduleUseCase = getUserScheduleUseCase;
        this.scheduleCodec = scheduleCodec;
    }

    public void registerRoutes(JavalinConfig config) {
        config.routes.post("/api/user/lookup", (Context ctx) -> {
            JsonObject json = plainGson.fromJson(ctx.body().trim(), JsonObject.class);
            String nif = extractNif(json);
            if (nif == null) {
                ctx.status(400);
                return;
            }

            Optional<User> userOpt = getUserUseCase.execute(nif);
            if (userOpt.isEmpty()) {
                ctx.status(400);
                return;
            }

            ctx.status(200).result(prettyGson.toJson(userOpt.get()));
        });

        config.routes.post("/api/user/schedule", (Context ctx) -> {
            JsonObject json = plainGson.fromJson(ctx.body().trim(), JsonObject.class);
            String nif = extractNif(json);
            if (nif == null) {
                ctx.status(400);
                return;
            }

            Optional<Schedule> scheduleOpt = getUserScheduleUseCase.executeByNif(nif);
            if (scheduleOpt.isEmpty()) {
                ctx.status(404);
                return;
            }

            ctx.status(200).result(scheduleCodec.toJson(scheduleOpt.get()));
        });

        config.routes.post("/api/user", (Context ctx) -> {
            User user = plainGson.fromJson(ctx.body().trim(), User.class);
            createUserUseCase.execute(user);
            ctx.status(200);
        });
    }

    private String extractNif(JsonObject json) {
        if (json == null || !json.has("nif") || json.get("nif").isJsonNull()) {
            return null;
        }
        String nif = json.get("nif").getAsString();
        return nif.isBlank() ? null : nif;
    }
}