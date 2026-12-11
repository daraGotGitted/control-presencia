package software.ulpgc;

import java.sql.SQLException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class TurnManagement {
    private static final ZoneId ZONE_ID = ZoneId.of("Europe/Madrid");
    private static final DateTimeFormatter TURN_DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public static boolean regTurn(User u, Schedule s) throws SQLException {
        return regTurn(u, s, null);
    }

    public static boolean regTurn(User u, Schedule s, String requestedType) throws SQLException {
        if (u == null || s == null) {
            return false;
        }

        LocalDate today = LocalDate.now(ZONE_ID);
        LocalTime now = LocalTime.now(ZONE_ID);
        String turnDate = today.format(TURN_DATE_FORMAT);

        List<Turn> userTurns = CPDBWrapper.getTurnRecord(u.nif());
        String lastTypeToday = getLastTypeForDate(userTurns, turnDate);

        String actionType = resolveActionType(requestedType, lastTypeToday);
        if (actionType == null) {
            return false;
        }

        if ("IN".equals(actionType)) {
            if ("IN".equals(lastTypeToday)) {
                return false;
            }
            if (!isWithinScheduledRange(s, today, now)) {
                return false;
            }
        } else if ("OUT".equals(actionType)) {
            if (!"IN".equals(lastTypeToday)) {
                return false;
            }
        }

        long epochSeconds = Instant.now().getEpochSecond();
        return CPDBWrapper.addTurn(u.nif(), u.name(), epochSeconds, today.getDayOfWeek().name(), turnDate, actionType);
    }

    private static String getLastTypeForDate(List<Turn> turns, String turnDate) {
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

    private static String resolveActionType(String requestedType, String lastTypeToday) {
        if (requestedType != null && !requestedType.isBlank()) {
            String normalized = requestedType.trim().toUpperCase();
            if ("IN".equals(normalized) || "OUT".equals(normalized)) {
                return normalized;
            }
            return null;
        }
        return "IN".equals(lastTypeToday) ? "OUT" : "IN";
    }

    private static boolean isWithinScheduledRange(Schedule s, LocalDate date, LocalTime now) {
        List<TimeRange> ranges = s.getRanges(date.getDayOfWeek());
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