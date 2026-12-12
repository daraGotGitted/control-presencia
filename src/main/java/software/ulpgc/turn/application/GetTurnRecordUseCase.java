package software.ulpgc.turn.application;

import software.ulpgc.turn.domain.Turn;
import software.ulpgc.turn.domain.TurnRepository;

import java.util.Collections;
import java.util.List;

public class GetTurnRecordUseCase {
    private final TurnRepository turnRepository;

    public GetTurnRecordUseCase(TurnRepository turnRepository) {
        this.turnRepository = turnRepository;
    }

    public List<Turn> execute(String nif) {
        if (nif == null || nif.isBlank()) {
            return Collections.emptyList();
        }
        return turnRepository.findByNif(nif);
    }
}