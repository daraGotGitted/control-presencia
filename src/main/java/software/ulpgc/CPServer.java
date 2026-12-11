package software.ulpgc;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import io.javalin.Javalin;

public class CPServer {
    public static void run() {
        Javalin.create(config -> {
            config.routes.get("/api/", ctx -> ctx.result("").status(200));

            config.routes.post("api/user/lookup", ctx -> {
                Gson gson = new GsonBuilder().setPrettyPrinting().create();
                String body = ctx.body().trim();

                JsonObject g = new Gson().fromJson(body, JsonObject.class);

                User u = CPDBWrapper.getUser(g.get("nif").getAsString());

                if(u == null) {
                    ctx.status(400);
                    return;
                }

                String res = gson.toJson(u);
                ctx.result(res).status(200);
            });

            config.routes.post("api/register", ctx -> {
                User u = ctx.bodyAsClass(User.class);
                Schedule s = CPDBWrapper.getSchedule(u.schedule());

                if(TurnManagement.regTurn(u, s)) {
                    ctx.result("Added turn").status(200);
                } else {
                    ctx.result("Error").status(400);
                }

            });

        }).start(8080);
    }
}
