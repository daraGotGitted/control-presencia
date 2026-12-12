package software.ulpgc.infrastructure.in.web;

import io.javalin.Javalin;
import io.javalin.http.Context;
import software.ulpgc.schedule.infrastructure.in.web.ScheduleController;
import software.ulpgc.turn.infrastructure.in.web.TurnController;
import software.ulpgc.user.infrastructure.in.web.UserController;

public class JavalinServerAdapter {
    private final int port;
    private final UserController userController;
    private final ScheduleController scheduleController;
    private final TurnController turnController;

    public JavalinServerAdapter(
            int port,
            UserController userController,
            ScheduleController scheduleController,
            TurnController turnController
    ) {
        this.port = port;
        this.userController = userController;
        this.scheduleController = scheduleController;
        this.turnController = turnController;
    }

    public void start() {
        Javalin.create(config -> {
            config.routes.get("/api/", (Context ctx) -> ctx.result("").status(200));
            userController.registerRoutes(config);
            scheduleController.registerRoutes(config);
            turnController.registerRoutes(config);
        }).start(port);
    }
}