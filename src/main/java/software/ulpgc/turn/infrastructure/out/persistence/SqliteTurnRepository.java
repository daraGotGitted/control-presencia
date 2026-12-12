package software.ulpgc.turn.infrastructure.out.persistence;

import software.ulpgc.turn.domain.Turn;
import software.ulpgc.turn.domain.TurnRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SqliteTurnRepository implements TurnRepository {
    private final Connection connection;

    public SqliteTurnRepository(Connection connection) {
        this.connection = connection;
    }

    @Override
    public List<Turn> findByNif(String nif) {
        List<Turn> turnArray = new ArrayList<>();
        String sql = "SELECT nif, name, date, day, turnDate, type FROM turnRecord WHERE nif = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, nif);
            try (ResultSet rs = stmt.executeQuery()) {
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
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Error querying turnRecord for nif=" + nif, e);
        }
        return turnArray;
    }

    @Override
    public boolean save(String nif, String name, long epochSeconds, String dayName, String turnDate, String type) {
        String sql = """
                INSERT INTO turnRecord (nif, name, date, day, turnDate, type)
                VALUES (?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, nif);
            stmt.setString(2, name);
            stmt.setLong(3, epochSeconds);
            stmt.setString(4, dayName);
            stmt.setString(5, turnDate);
            stmt.setString(6, type);
            stmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}