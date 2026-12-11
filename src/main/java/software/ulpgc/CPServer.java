package software.ulpgc;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import io.javalin.Javalin;

import java.util.ArrayList;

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
                String body = ctx.body().trim();
                JsonObject json = new Gson().fromJson(body, JsonObject.class);
                User u = new Gson().fromJson(body, User.class);

                if (u == null || u.nif() == null) {
                    ctx.result("Invalid user").status(400);
                    return;
                }

                User dbUser = CPDBWrapper.getUser(u.nif());
                if (dbUser == null) {
                    ctx.result("User not found").status(404);
                    return;
                }

                String requestedType = (json != null && json.has("type") && !json.get("type").isJsonNull())
                        ? json.get("type").getAsString()
                        : null;

                Schedule s = CPDBWrapper.getSchedule(dbUser.schedule());

                if (TurnManagement.regTurn(dbUser, s, requestedType)) {
                    ctx.result("Added turn").status(200);
                } else {
                    ctx.result("Error").status(400);
                }
            });

            config.routes.post("api/schedule", ctx -> {
                String res = ctx.body().trim();
                int id = CPDBWrapper.addSchedule(res);
                if(id == -1) {
                    ctx.status(400);
                    return;
                }
                ctx.result(String.valueOf(id)).status(200);
            });

            config.routes.post("api/user/schedule", ctx -> {
                String body = ctx.body().trim();

                JsonObject g = new Gson().fromJson(body, JsonObject.class);

                User u = CPDBWrapper.getUser(g.get("nif").getAsString());
                Schedule s = CPDBWrapper.getSchedule(u.schedule());
                ctx.result(ScheduleSerializer.toJson(s)).status(200);
            });

            config.routes.post("api/user", ctx -> {
                User user = ctx.bodyAsClass(User.class);
                CPDBWrapper.addUser(user);
                ctx.status(200);
            });

            config.routes.post("api/record", ctx -> {
                Gson gson = new GsonBuilder().setPrettyPrinting().create();
                String body = ctx.body().trim();

                JsonObject g = new Gson().fromJson(body, JsonObject.class);

                ArrayList<Turn> res = CPDBWrapper.getTurnRecord(g.get("nif").getAsString());
                if(res.isEmpty()) {
                    ctx.result("").status(400);
                    return;
                }
                ctx.result(gson.toJson(res)).status(200);
            });

        }).start(8080);
    }
}
