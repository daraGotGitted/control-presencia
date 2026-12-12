import software.ulpgc.infrastructure.in.web.JavalinServerAdapter;
import software.ulpgc.schedule.application.CreateScheduleUseCase;
import software.ulpgc.schedule.domain.Schedule;
import software.ulpgc.schedule.domain.ScheduleRepository;
import software.ulpgc.schedule.domain.TimeRange;
import software.ulpgc.schedule.infrastructure.in.web.ScheduleController;
import software.ulpgc.schedule.infrastructure.out.persistence.SqliteScheduleRepository;
import software.ulpgc.schedule.infrastructure.out.serialization.ScheduleJsonCodec;
import software.ulpgc.shared.domain.ClockPort;
import software.ulpgc.shared.infrastructure.time.SystemClockAdapter;
import software.ulpgc.turn.application.GetTurnRecordUseCase;
import software.ulpgc.turn.application.RegisterTurnUseCase;
import software.ulpgc.turn.domain.TurnRepository;
import software.ulpgc.turn.infrastructure.in.web.TurnController;
import software.ulpgc.turn.infrastructure.out.persistence.SqliteTurnRepository;
import software.ulpgc.user.application.CreateUserUseCase;
import software.ulpgc.user.application.GetUserScheduleUseCase;
import software.ulpgc.user.application.GetUserUseCase;
import software.ulpgc.user.domain.UserRepository;
import software.ulpgc.user.infrastructure.in.web.UserController;
import software.ulpgc.user.infrastructure.out.persistence.SqliteUserRepository;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.time.ZoneId;

public class Main {
    private static final ZoneId MADRID_ZONE = ZoneId.of("Europe/Madrid");

    public static void main(String[] args) throws SQLException {
        String dbPath = System.getenv().getOrDefault("DB_PATH", "./data/chess.db");
        Connection connection = DriverManager.getConnection("jdbc:sqlite:" + dbPath);

        ClockPort clockPort = new SystemClockAdapter(MADRID_ZONE);
        ScheduleJsonCodec scheduleCodec = new ScheduleJsonCodec();

        UserRepository userRepository = new SqliteUserRepository(connection);
        ScheduleRepository scheduleRepository = new SqliteScheduleRepository(connection, scheduleCodec);
        TurnRepository turnRepository = new SqliteTurnRepository(connection);

        GetUserUseCase getUserUseCase = new GetUserUseCase(userRepository);
        CreateUserUseCase createUserUseCase = new CreateUserUseCase(userRepository);
        GetUserScheduleUseCase getUserScheduleUseCase = new GetUserScheduleUseCase(userRepository, scheduleRepository);
        CreateScheduleUseCase createScheduleUseCase = new CreateScheduleUseCase(scheduleRepository);
        RegisterTurnUseCase registerTurnUseCase = new RegisterTurnUseCase(
                userRepository,
                scheduleRepository,
                turnRepository,
                clockPort
        );
        GetTurnRecordUseCase getTurnRecordUseCase = new GetTurnRecordUseCase(turnRepository);

        UserController userController = new UserController(
                getUserUseCase,
                createUserUseCase,
                getUserScheduleUseCase,
                scheduleCodec
        );
        ScheduleController scheduleController = new ScheduleController(createScheduleUseCase);
        TurnController turnController = new TurnController(registerTurnUseCase, getTurnRecordUseCase);

        JavalinServerAdapter server = new JavalinServerAdapter(
                8080,
                userController,
                scheduleController,
                turnController
        );
        server.start();
    }
}