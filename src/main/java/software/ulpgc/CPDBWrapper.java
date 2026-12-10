package software.ulpgc;

import java.sql.*;

public class CPDBWrapper {
    private static Connection conn;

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
                    new DNI(rs.getString("nif")),
                    rs.getString("type")
            );
        }
        return null;
    }

    public static void addSchedule(String schedule) throws SQLException {
        PreparedStatement s = conn.prepareStatement("INSERT INTO schedules(schedule) VALUES (?)");
        s.setString(1, schedule);
        s.executeUpdate();
    }

    /*
    * CREATE TABLE IF NOT EXISTS turnRecord (
    id INTEGER PRIMARY KEY,
    nif TEXT NOT NULL,
    name TEXT NOT NULL,
    date DATETIME,
    day TEXT NOT NULL
);
    * */

    public static void addTurn(String schedule) throws SQLException {
        PreparedStatement s = conn.prepareStatement("INSERT INTO schedules(schedule) VALUES (?)");
        s.setString(1, schedule);
        s.executeUpdate();
    }

}
