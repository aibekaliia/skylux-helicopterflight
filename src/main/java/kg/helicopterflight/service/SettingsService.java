package kg.helicopterflight.service;

import kg.helicopterflight.repository.SettingRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/** Contacts and options the admin can change: WhatsApp link, email, phone, hero video... */
@Service
public class SettingsService {

    public static final List<String> KEYS =
            List.of("whatsapp", "email", "phone", "address", "instagram", "hero_video", "company_name", "description", "gold", "hero_image", "theme",
                    "notice", "booking_terms", "cancel_terms", "payment_info");

    private final SettingRepository settingRepository;

    public SettingsService(SettingRepository settingRepository) {
        this.settingRepository = settingRepository;
    }

    public Map<String, String> findAll() {
        return settingRepository.findAll();
    }

    public void update(Map<String, String> params) {
        for (String key : KEYS) {
            String value = params.get(key);
            if (value != null) {
                settingRepository.save(key, value.trim());
            }
        }
    }
}
