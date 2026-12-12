package software.ulpgc.user.application;

import software.ulpgc.user.domain.User;
import software.ulpgc.user.domain.UserRepository;

public class CreateUserUseCase {
    private final UserRepository userRepository;

    public CreateUserUseCase(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public void execute(User user) {
        if (user == null) {
            throw new IllegalArgumentException("User must not be null");
        }
        userRepository.save(user);
    }
}