package kg.helicopterflight.repository;

import kg.helicopterflight.model.FaqItem;

import java.util.List;

public interface FaqRepository {
    List<FaqItem> findAll();
}
