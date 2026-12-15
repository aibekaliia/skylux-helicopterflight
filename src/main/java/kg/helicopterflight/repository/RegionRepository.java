package kg.helicopterflight.repository;

import kg.helicopterflight.model.Region;

import java.util.List;
import java.util.Optional;

public interface RegionRepository {
    List<Region> findAll();
    Optional<Region> findById(Long id);
    Optional<Region> findByCode(String code);
}
