package software.ulpgc;

import io.javalin.Javalin;

public class CPServer {
    public static void run() {
        Javalin.create(config -> {
            config.routes.get("/api/", ctx -> ctx.result("").status(200));
        }).start(8080);
    }
}
