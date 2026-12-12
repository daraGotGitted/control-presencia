package software.ulpgc.schedule.infrastructure.out.persistence;

import software.ulpgc.schedule.domain.Schedule;
import software.ulpgc.schedule.domain.ScheduleRepository;
import software.ulpgc.schedule.infrastructure.out.serialization.ScheduleJsonCodec;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Optional;

public class SqliteScheduleRepository implements ScheduleRepository {
    private final Connection connection;
    private final ScheduleJsonCodec codec;

    public SqliteScheduleRepository(Connection connection, ScheduleJsonCodec codec) {
        this.connection = connection;
        this.codec = codec;
    }

    @Override
    public Optional<Schedule> findById(int id) {
        String sql = "SELECT schedule FROM schedules WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(codec.fromJson(rs.getString("schedule")));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Error querying schedule id=" + id, e);
        }
    }

    @Override
    public Optional<Schedule> findByIdOrDefault(int id) {
        Optional<Schedule> found = findById(id);
        if (found.isPresent()) {
            return found;
        }
        String sql = "SELECT schedule FROM schedules ORDER BY id ASC LIMIT 1";
        try (PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                return Optional.of(codec.fromJson(rs.getString("schedule")));
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new IllegalStateException("Error querying default schedule", e);
        }
    }

    @Override
    public int saveJson(String scheduleJson) {
        String sql = "INSERT INTO schedules(schedule) VALUES (?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, scheduleJson);
            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                return -1;
            }
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    return generatedKeys.getInt(1);
                }
                return -1;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Error saving schedule JSON", e);
        }
    }

    @Override
    public int save(Schedule schedule) {
        return saveJson(codec.toJson(schedule));
    }
}