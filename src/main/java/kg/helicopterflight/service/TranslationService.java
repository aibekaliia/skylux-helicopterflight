package kg.helicopterflight.service;

import kg.helicopterflight.model.Localized;
import kg.helicopterflight.repository.TranslationRepository;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Puts texts of the right language into regions, helicopters, tours and FAQ items. */
@Service
public class TranslationService {

    public static final String REGION = "region";
    public static final String HELICOPTER = "helicopter";
    public static final String TOUR = "tour";
    public static final String FAQ = "faq";

    /** Languages the admin can edit in the forms. The other languages fall back to English. */
    public static final List<String> EDITABLE_LANGS = List.of("en", "ru", "ky");

    private final TranslationRepository translationRepository;

    public TranslationService(TranslationRepository translationRepository) {
        this.translationRepository = translationRepository;
    }

    /** English is the base. If a text exists in the chosen language it replaces the English one. */
    public void localize(Collection<? extends Localized> items, String entityType, String lang) {
        Map<Long, Map<String, String>> english = translationRepository.findByType(entityType, "en");
        Map<Long, Map<String, String>> chosen = "en".equals(lang)
                ? new HashMap<>() : translationRepository.findByType(entityType, lang);
        for (Localized item : items) {
            Map<String, String> texts = new HashMap<>(english.getOrDefault(item.getId(), new HashMap<>()));
            texts.putAll(chosen.getOrDefault(item.getId(), new HashMap<>()));
            item.setI18n(texts);
        }
    }

    public void localize(Localized item, String entityType, String lang) {
        localize(List.of(item), entityType, lang);
    }

    /** For the admin forms: keys like "ru_title". */
    public Map<String, String> loadForEdit(String entityType, Long entityId) {
        return translationRepository.findOne(entityType, entityId);
    }

    /** Saves form fields named tr_{lang}_{field}, for example tr_ru_title. Empty fields are skipped. */
    public void saveFromParams(String entityType, Long entityId, Map<String, String> params, List<String> fields) {
        for (String lang : EDITABLE_LANGS) {
            for (String field : fields) {
                String value = params.get("tr_" + lang + "_" + field);
                if (value != null && !value.trim().isEmpty()) {
                    translationRepository.save(entityType, entityId, lang, field, value.trim());
                }
            }
        }
    }

    public void deleteAll(String entityType, Long entityId) {
        translationRepository.deleteByEntity(entityType, entityId);
    }
}
