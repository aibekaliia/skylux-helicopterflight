package kg.helicopterflight.model;

import java.util.HashMap;
import java.util.Map;

/**
 * Base class for everything that has texts in many languages (tour title, FAQ question, ...).
 * The service fills the map i18n with the texts of the current language.
 */
public abstract class Localized {

    private Map<String, String> i18n = new HashMap<>();

    public abstract Long getId();

    protected String text(String field) {
        return i18n.getOrDefault(field, "");
    }

    public Map<String, String> getI18n() { return i18n; }
    public void setI18n(Map<String, String> i18n) { this.i18n = i18n; }
}
