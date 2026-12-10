import software.ulpgc.*;

import java.sql.SQLException;
import java.time.DayOfWeek;
import java.time.LocalTime;

public class Main {
    public void main() throws SQLException {
        //CPDBWrapper.run();
        //CPServer.run();

        Schedule sc = new Schedule();
        TimeRange tr = new TimeRange(
                LocalTime.of(8,0),
                LocalTime.of(17,30)
        );

        sc.add(DayOfWeek.MONDAY, tr);
        sc.add(DayOfWeek.TUESDAY, tr);
        sc.add(DayOfWeek.WEDNESDAY, tr);
        sc.add(DayOfWeek.THURSDAY, tr);
        sc.add(DayOfWeek.FRIDAY, tr);
        //CPDBWrapper.addSchedule(ScheduleSerializer.toJson(sc));

    }
}
