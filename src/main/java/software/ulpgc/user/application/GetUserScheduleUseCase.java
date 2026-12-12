package software.ulpgc.user.application;

import software.ulpgc.schedule.domain.Schedule;
import software.ulpgc.schedule.domain.ScheduleRepository;
import software.ulpgc.user.domain.User;
import software.ulpgc.user.domain.UserRepository;

import java.util.Optional;

public class GetUserScheduleUseCase {
    private final UserRepository userRepository;
    private final ScheduleRepository scheduleRepository;

    public GetUserScheduleUseCase(UserRepository userRepository, ScheduleRepository scheduleRepository) {
        this.userRepository = userRepository;
        this.scheduleRepository = scheduleRepository;
    }

    public Optional<Schedule> executeByNif(String nif) {
        if (nif == null || nif.isBlank()) {
            return Optional.empty();
        }
        Optional<User> userOpt = userRepository.findByNif(nif);
        if (userOpt.isEmpty()) {
            return Optional.empty();
        }
        return scheduleRepository.findById(userOpt.get().schedule());
    }
}