package software.ulpgc;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.sql.*;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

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

    public static ArrayList<Turn> getTurnRecord(String nif) throws SQLException {
        ArrayList<Turn> turnArray = new ArrayList<>();
        PreparedStatement s = conn.prepareStatement("SELECT * FROM turnRecord WHERE nif=?");
        s.setString(1, nif);
        ResultSet rs = s.executeQuery();

        while (rs.next()) {
            turnArray.add(new Turn(
                    rs.getString("nif"),
                    rs.getString("name"),
                    rs.getLong("date"),
                    rs.getString("day"),
                    rs.getString("turnDate"),
                    rs.getString("type")
            ));
        }
        return turnArray;
    }

    public static boolean addTurn(String nif, String name, long epochSeconds, String dayName, String turnDate, String type) {
        String sql = """
            INSERT INTO turnRecord (nif, name, date, day, turnDate, type)
            VALUES (?, ?, ?, ?, ?, ?)
            """;

        try (PreparedStatement s = conn.prepareStatement(sql)) {
            s.setString(1, nif);
            s.setString(2, name);
            s.setLong(3, epochSeconds);
            s.setString(4, dayName);
            s.setString(5, turnDate);
            s.setString(6, type);
            s.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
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

    public static void addUser(User user) throws SQLException {
        PreparedStatement s = conn.prepareStatement("INSERT INTO users(nif, name, surname, type, schedule) VALUES (?,?,?,?,?)");
        s.setString(1, user.nif());
        s.setString(2, user.name());
        s.setString(3, user.surname());
        s.setString(4, user.type());
        s.setInt(5, user.schedule());

        s.executeUpdate();
    }

    public static int addSchedule(String schedule) throws SQLException {
        String sql = "INSERT INTO schedules(schedule) VALUES (?)";

        try (PreparedStatement s = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            s.setString(1, schedule);
            int affectedRows = s.executeUpdate();

            if (affectedRows == 0) {
                throw new SQLException();
            }

            try (ResultSet generatedKeys = s.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    return generatedKeys.getInt(1);
                } else {
                    throw new SQLException();
                }
            }
        }
    }
}
