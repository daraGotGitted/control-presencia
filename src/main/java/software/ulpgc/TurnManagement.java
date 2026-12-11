package software.ulpgc;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;

public class TurnManagement {
    public static boolean regTurn(User u, Schedule s) throws SQLException {
        TimeRange tr = s.get(LocalDate.now().getDayOfWeek());
        if(LocalTime.now().isBefore(tr.start()) || LocalTime.now().isAfter(tr.end())) return false;
        return CPDBWrapper.addTurn(u.nif(), u.name());
    }
}
