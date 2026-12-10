package software.ulpgc;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import io.javalin.Javalin;

public class CPServer {
    public static void run() {
        Javalin.create(config -> {
            config.routes.get("/api/", ctx -> ctx.result("").status(200));

            config.routes.post("api/user/lookup", ctx -> {
                DNI dni = ctx.bodyAsClass(DNI.class);
                User u = CPDBWrapper.getUser(dni.nif());

                if(u == null) {
                    ctx.status(400);
                    return;
                }

                Gson gson = new GsonBuilder().setPrettyPrinting().create();
                String res = gson.toJson(u);
                ctx.result(res).status(200);
            });

        }).start(8080);
    }
}
