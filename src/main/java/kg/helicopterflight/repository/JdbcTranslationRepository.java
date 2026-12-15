package kg.helicopterflight.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.Map;

@Repository
public class JdbcTranslationRepository implements TranslationRepository {

    private final JdbcTemplate jdbc;

    public JdbcTranslationRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Map<Long, Map<String, String>> findByType(String entityType, String lang) {
        Map<Long, Map<String, String>> result = new HashMap<>();
        jdbc.query("SELECT entity_id, field_name, content FROM translation WHERE entity_type = ? AND lang = ?",
                rs -> {
                    result.computeIfAbsent(rs.getLong("entity_id"), k -> new HashMap<>())
                            .put(rs.getString("field_name"), rs.getString("content"));
                }, entityType, lang);
        return result;
    }

    @Override
    public Map<String, String> findOne(String entityType, Long entityId) {
        Map<String, String> result = new HashMap<>();
        jdbc.query("SELECT lang, field_name, content FROM translation WHERE entity_type = ? AND entity_id = ?",
                rs -> {
                    result.put(rs.getString("lang") + "_" + rs.getString("field_name"), rs.getString("content"));
                }, entityType, entityId);
        return result;
    }

    @Override
    public void save(String entityType, Long entityId, String lang, String field, String content) {
        int updated = jdbc.update("UPDATE translation SET content = ? "
                + "WHERE entity_type = ? AND entity_id = ? AND lang = ? AND field_name = ?",
                content, entityType, entityId, lang, field);
        if (updated == 0) {
            jdbc.update("INSERT INTO translation (entity_type, entity_id, lang, field_name, content) VALUES (?, ?, ?, ?, ?)",
                    entityType, entityId, lang, field, content);
        }
    }

    @Override
    public void deleteByEntity(String entityType, Long entityId) {
        jdbc.update("DELETE FROM translation WHERE entity_type = ? AND entity_id = ?", entityType, entityId);
    }
}
