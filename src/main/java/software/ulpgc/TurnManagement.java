package software.ulpgc;

import java.time.LocalDate;
import java.time.LocalTime;

public class TurnManagement {
    public static void regTurn(Schedule s) {
        TimeRange tr = s.get(LocalDate.now().getDayOfWeek());
        if(LocalTime.now().isBefore(tr.start())) return;

    }
}
