package kg.helicopterflight.repository;

import kg.helicopterflight.model.Helicopter;

import java.util.List;
import java.util.Optional;

public interface HelicopterRepository {
    List<Helicopter> findAll();
    Optional<Helicopter> findById(Long id);
    /** Inserts when id is null, otherwise updates. */
    Helicopter save(Helicopter helicopter);
    void deleteById(Long id);
}
