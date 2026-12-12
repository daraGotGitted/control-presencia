package software.ulpgc.turn.application;

import software.ulpgc.schedule.domain.Schedule;
import software.ulpgc.schedule.domain.ScheduleRepository;
import software.ulpgc.schedule.domain.TimeRange;
import software.ulpgc.shared.domain.ClockPort;
import software.ulpgc.turn.domain.Turn;
import software.ulpgc.turn.domain.TurnRepository;
import software.ulpgc.user.domain.User;
import software.ulpgc.user.domain.UserRepository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class RegisterTurnUseCase {
    private static final DateTimeFormatter TURN_DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private final UserRepository userRepository;
    private final ScheduleRepository scheduleRepository;
    private final TurnRepository turnRepository;
    private final ClockPort clockPort;

    public RegisterTurnUseCase(
            UserRepository userRepository,
            ScheduleRepository scheduleRepository,
            TurnRepository turnRepository,
            ClockPort clockPort
    ) {
        this.userRepository = userRepository;
        this.scheduleRepository = scheduleRepository;
        this.turnRepository = turnRepository;
        this.clockPort = clockPort;
    }

    public boolean execute(String nif) {
        return execute(nif, null);
    }

    public boolean execute(String nif, String requestedType) {
        if (nif == null || nif.isBlank()) {
            return false;
        }

        User user = userRepository.findByNif(nif).orElse(null);
        if (user == null) {
            return false;
        }

        Schedule schedule = scheduleRepository.findByIdOrDefault(user.schedule()).orElse(null);
        if (schedule == null) {
            return false;
        }

        LocalDate today = clockPort.today();
        LocalTime now = clockPort.now();
        String turnDate = today.format(TURN_DATE_FORMAT);

        List<Turn> userTurns = turnRepository.findByNif(user.nif());
        String lastTypeToday = getLastTypeForDate(userTurns, turnDate);

        String actionType = resolveActionType(requestedType, lastTypeToday);
        if (actionType == null) {
            return false;
        }

        if ("IN".equals(actionType)) {
            if ("IN".equals(lastTypeToday)) {
                return false;
            }
            if (!isWithinScheduledRange(schedule, today, now)) {
                return false;
            }
        } else if ("OUT".equals(actionType)) {
            if (!"IN".equals(lastTypeToday)) {
                return false;
            }
        }

        long epochSeconds = clockPort.epochSecond();
        return turnRepository.save(
                user.nif(),
                user.name(),
                epochSeconds,
                today.getDayOfWeek().name(),
                turnDate,
                actionType
        );
    }

    private String getLastTypeForDate(List<Turn> turns, String turnDate) {
        if (turns == null || turns.isEmpty()) {
            return null;
        }

        Turn latest = null;
        int dayCount = 0;

        for (Turn t : turns) {
            if (turnDate.equals(t.date())) {
                dayCount++;
                if (latest == null || t.epoch() >= latest.epoch()) {
                    latest = t;
                }
            }
        }

        if (latest == null) {
            return null;
        }

        if (latest.type() != null && !latest.type().isBlank()) {
            return latest.type().trim().toUpperCase();
        }

        return (dayCount % 2 == 1) ? "IN" : "OUT";
    }

    private String resolveActionType(String requestedType, String lastTypeToday) {
        if (requestedType != null && !requestedType.isBlank()) {
            String normalized = requestedType.trim().toUpperCase();
            if ("IN".equals(normalized) || "OUT".equals(normalized)) {
                return normalized;
            }
            return null;
        }
        return "IN".equals(lastTypeToday) ? "OUT" : "IN";
    }

    private boolean isWithinScheduledRange(Schedule schedule, LocalDate date, LocalTime now) {
        List<TimeRange> ranges = schedule.getRanges(date.getDayOfWeek());
        if (ranges == null || ranges.isEmpty()) {
            return false;
        }

        for (TimeRange tr : ranges) {
            LocalTime start = tr.start();
            LocalTime end = tr.end();

            if (!end.isBefore(start)) {
                if (!now.isBefore(start) && !now.isAfter(end)) {
                    return true;
                }
            } else {
                if (!now.isBefore(start) || !now.isAfter(end)) {
                    return true;
                }
            }
        }
        return false;
    }
}