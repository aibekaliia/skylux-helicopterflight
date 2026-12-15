package kg.helicopterflight.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.LinkedHashMap;
import java.util.Map;

@Repository
public class JdbcSettingRepository implements SettingRepository {

    private final JdbcTemplate jdbc;

    public JdbcSettingRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Map<String, String> findAll() {
        Map<String, String> result = new LinkedHashMap<>();
        jdbc.query("SELECT setting_key, setting_value FROM site_setting ORDER BY setting_key",
                rs -> {
                    String value = rs.getString("setting_value");
                    result.put(rs.getString("setting_key"), value == null ? "" : value);
                });
        return result;
    }

    @Override
    public void save(String key, String value) {
        int updated = jdbc.update("UPDATE site_setting SET setting_value = ? WHERE setting_key = ?", value, key);
        if (updated == 0) {
            jdbc.update("INSERT INTO site_setting (setting_key, setting_value) VALUES (?, ?)", key, value);
        }
    }
}
