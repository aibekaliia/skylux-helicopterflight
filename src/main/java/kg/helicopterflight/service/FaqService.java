package kg.helicopterflight.service;

import kg.helicopterflight.model.FaqItem;
import kg.helicopterflight.repository.FaqRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FaqService {

    private final FaqRepository faqRepository;
    private final TranslationService translationService;

    public FaqService(FaqRepository faqRepository, TranslationService translationService) {
        this.faqRepository = faqRepository;
        this.translationService = translationService;
    }

    public List<FaqItem> findAll(String lang) {
        List<FaqItem> items = faqRepository.findAll();
        translationService.localize(items, TranslationService.FAQ, lang);
        return items;
    }
}
