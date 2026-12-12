package software.ulpgc.schedule.domain;

import java.util.Optional;

public interface ScheduleRepository {
    Optional<Schedule> findById(int id);
    Optional<Schedule> findByIdOrDefault(int id);
    int saveJson(String scheduleJson);
    int save(Schedule schedule);
}