package software.ulpgc.turn.infrastructure.in.web;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;
import software.ulpgc.turn.application.GetTurnRecordUseCase;
import software.ulpgc.turn.application.RegisterTurnUseCase;
import software.ulpgc.turn.domain.Turn;

import java.util.List;

public class TurnController {
    private final RegisterTurnUseCase registerTurnUseCase;
    private final GetTurnRecordUseCase getTurnRecordUseCase;
    private final Gson plainGson = new Gson();
    private final Gson prettyGson = new GsonBuilder().setPrettyPrinting().create();

    public TurnController(RegisterTurnUseCase registerTurnUseCase, GetTurnRecordUseCase getTurnRecordUseCase) {
        this.registerTurnUseCase = registerTurnUseCase;
        this.getTurnRecordUseCase = getTurnRecordUseCase;
    }

    public void registerRoutes(JavalinConfig config) {
        config.routes.post("/api/register", (Context ctx) -> {
            String body = ctx.body().trim();
            JsonObject json = plainGson.fromJson(body, JsonObject.class);
            String nif = (json != null && json.has("nif") && !json.get("nif").isJsonNull())
                    ? json.get("nif").getAsString()
                    : null;

            if (nif == null || nif.isBlank()) {
                ctx.result("Invalid user").status(400);
                return;
            }

            String requestedType = (json.has("type") && !json.get("type").isJsonNull())
                    ? json.get("type").getAsString()
                    : null;

            if (registerTurnUseCase.execute(nif, requestedType)) {
                ctx.result("Added turn").status(200);
            } else {
                ctx.result("Error").status(400);
            }
        });

        config.routes.post("/api/record", (Context ctx) -> {
            String body = ctx.body().trim();
            JsonObject json = plainGson.fromJson(body, JsonObject.class);
            String nif = (json != null && json.has("nif") && !json.get("nif").isJsonNull())
                    ? json.get("nif").getAsString()
                    : null;

            List<Turn> record = getTurnRecordUseCase.execute(nif);
            if (record.isEmpty()) {
                ctx.result("").status(400);
                return;
            }
            ctx.result(prettyGson.toJson(record)).status(200);
        });
    }
}