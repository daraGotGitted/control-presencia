package software.ulpgc.user.domain;

import java.util.Optional;

public interface UserRepository {
    Optional<User> findByNif(String nif);
    void save(User user);
}