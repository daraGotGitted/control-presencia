package software.ulpgc.user.infrastructure.out.persistence;

import software.ulpgc.user.domain.User;
import software.ulpgc.user.domain.UserRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class SqliteUserRepository implements UserRepository {
    private final Connection connection;

    public SqliteUserRepository(Connection connection) {
        this.connection = connection;
    }

    @Override
    public Optional<User> findByNif(String nif) {
        String sql = "SELECT name, surname, nif, type, schedule FROM users WHERE nif = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, nif);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new User(
                            rs.getString("name"),
                            rs.getString("surname"),
                            rs.getString("nif"),
                            rs.getString("type"),
                            rs.getInt("schedule")
                    ));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Error querying user with nif=" + nif, e);
        }
    }

    @Override
    public void save(User user) {
        String sql = "INSERT INTO users(nif, name, surname, type, schedule) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, user.nif());
            stmt.setString(2, user.name());
            stmt.setString(3, user.surname());
            stmt.setString(4, user.type());
            stmt.setInt(5, user.schedule());
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Error saving user with nif=" + user.nif(), e);
        }
    }
}