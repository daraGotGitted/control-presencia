package software.ulpgc.turn.domain;

import java.util.List;

public interface TurnRepository {
    List<Turn> findByNif(String nif);
    boolean save(String nif, String name, long epochSeconds, String dayName, String turnDate, String type);
}