package kg.helicopterflight.repository;

import java.util.Map;

public interface TranslationRepository {
    /** All texts of one entity type in one language: entityId -> (field -> text). */
    Map<Long, Map<String, String>> findByType(String entityType, String lang);

    /** All texts of one entity, keys look like "ru_title". Used by the admin forms. */
    Map<String, String> findOne(String entityType, Long entityId);

    void save(String entityType, Long entityId, String lang, String field, String content);

    void deleteByEntity(String entityType, Long entityId);
}
