package software.ulpgc.schedule.application;

import software.ulpgc.schedule.domain.Schedule;
import software.ulpgc.schedule.domain.ScheduleRepository;

public class CreateScheduleUseCase {
    private final ScheduleRepository scheduleRepository;

    public CreateScheduleUseCase(ScheduleRepository scheduleRepository) {
        this.scheduleRepository = scheduleRepository;
    }

    public int executeFromJson(String scheduleJson) {
        return scheduleRepository.saveJson(scheduleJson);
    }

    public int execute(Schedule schedule) {
        return scheduleRepository.save(schedule);
    }
}