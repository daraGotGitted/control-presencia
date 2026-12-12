package software.ulpgc.user.application;

import software.ulpgc.user.domain.User;
import software.ulpgc.user.domain.UserRepository;

import java.util.Optional;

public class GetUserUseCase {
    private final UserRepository userRepository;

    public GetUserUseCase(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public Optional<User> execute(String nif) {
        if (nif == null || nif.isBlank()) {
            return Optional.empty();
        }
        return userRepository.findByNif(nif);
    }
}