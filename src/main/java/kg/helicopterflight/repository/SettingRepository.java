package kg.helicopterflight.repository;

import java.util.Map;

public interface SettingRepository {
    Map<String, String> findAll();
    /** Updates the value, or inserts the key if it does not exist. */
    void save(String key, String value);
}
