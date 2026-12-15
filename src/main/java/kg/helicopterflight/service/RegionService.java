package kg.helicopterflight.service;

import kg.helicopterflight.exception.ResourceNotFoundException;
import kg.helicopterflight.model.Region;
import kg.helicopterflight.repository.RegionRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RegionService {

    private final RegionRepository regionRepository;
    private final TranslationService translationService;

    public RegionService(RegionRepository regionRepository, TranslationService translationService) {
        this.regionRepository = regionRepository;
        this.translationService = translationService;
    }

    public List<Region> findAll(String lang) {
        List<Region> regions = regionRepository.findAll();
        translationService.localize(regions, TranslationService.REGION, lang);
        return regions;
    }

    public Region get(Long id, String lang) {
        Region region = regionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Region", id));
        translationService.localize(region, TranslationService.REGION, lang);
        return region;
    }

    public Region findByCode(String code, String lang) {
        Region region = regionRepository.findByCode(code)
                .orElseThrow(() -> new ResourceNotFoundException("Region", 0L));
        translationService.localize(region, TranslationService.REGION, lang);
        return region;
    }
}
