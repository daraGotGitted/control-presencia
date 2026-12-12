package software.ulpgc.schedule.infrastructure.in.web;

import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;
import software.ulpgc.schedule.application.CreateScheduleUseCase;

public class ScheduleController {
    private final CreateScheduleUseCase createScheduleUseCase;

    public ScheduleController(CreateScheduleUseCase createScheduleUseCase) {
        this.createScheduleUseCase = createScheduleUseCase;
    }

    public void registerRoutes(JavalinConfig config) {
        config.routes.post("/api/schedule", (Context ctx) -> {
            String body = ctx.body().trim();
            int id = createScheduleUseCase.executeFromJson(body);
            if (id == -1) {
                ctx.status(400);
                return;
            }
            ctx.status(200).result(String.valueOf(id));
        });
    }
}