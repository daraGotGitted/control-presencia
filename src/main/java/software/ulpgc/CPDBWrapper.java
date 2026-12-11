package software.ulpgc;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.sql.*;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class CPDBWrapper {
    private static Connection conn;
    private static final Gson GSON = new GsonBuilder()
            .registerTypeAdapter(Schedule.class, new ScheduleDeserializer())
            .create();

    public static void run() throws SQLException {
        String url;
        String dbPath = System.getenv().getOrDefault("DB_PATH", "./data/chess.db");
        url = "jdbc:sqlite:" + dbPath;
        conn = DriverManager.getConnection(url);
    }

    public static User getUser(String nif) throws SQLException {
        PreparedStatement s = conn.prepareStatement("SELECT * FROM users WHERE nif=?");
        s.setString(1, nif);
        ResultSet rs = s.executeQuery();
        if(rs.next()) {
            return new User(
                    rs.getString("name"),
                    rs.getString("surname"),
                    rs.getString("nif"),
                    rs.getString("type"),
                    rs.getInt("schedule")
            );
        }
        return null;
    }

    public static Schedule getSchedule(int id) throws SQLException {
        PreparedStatement s = conn.prepareStatement("SELECT * FROM schedules WHERE id=?");
        s.setInt(1, id);
        ResultSet rs = s.executeQuery();
        if(rs.next()) {
            String json = rs.getString("schedule");
            if (json == null || json.isBlank()) {
                return new Schedule();
            }
            return GSON.fromJson(json, Schedule.class);
        }
        return null;
    }

    public static int addSchedule(String schedule) throws SQLException {
        String sql = "INSERT INTO schedules(schedule) VALUES (?)";

        try (PreparedStatement s = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            s.setString(1, schedule);
            int affectedRows = s.executeUpdate();

            if (affectedRows == 0) {
                throw new SQLException("No se pudo insertar el schedule, no se afectaron filas.");
            }

            try (ResultSet generatedKeys = s.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    return generatedKeys.getInt(1);
                } else {
                    throw new SQLException("Se insertó el schedule pero no se obtuvo ningún ID.");
                }
            }
        }
    }

    private static final DateTimeFormatter TURN_DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public static boolean addTurn(String nif, String name) {
        String sql = """
            INSERT INTO turnRecord (nif, name, date, day, turnDate)
            VALUES (?, ?, ?, ?, ?)
            """;

        LocalDateTime now = LocalDateTime.now();
        DayOfWeek dayOfWeek = now.getDayOfWeek();
        String turnDate = now.toLocalDate().format(TURN_DATE_FORMAT);

        try (PreparedStatement s = conn.prepareStatement(sql)) {
            s.setString(1, nif);
            s.setString(2, name);
            s.setObject(3, Timestamp.valueOf(now));
            s.setString(4, dayOfWeek.name());
            s.setString(5, turnDate);
            s.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

}
