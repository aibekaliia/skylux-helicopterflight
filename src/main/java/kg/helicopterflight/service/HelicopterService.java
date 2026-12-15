package kg.helicopterflight.service;

import kg.helicopterflight.exception.ResourceNotFoundException;
import kg.helicopterflight.exception.ValidationException;
import kg.helicopterflight.model.Helicopter;
import kg.helicopterflight.repository.BookingRepository;
import kg.helicopterflight.repository.HelicopterRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Year;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class HelicopterService {

    private final HelicopterRepository helicopterRepository;
    private final BookingRepository bookingRepository;
    private final TranslationService translationService;

    // Constructor injection (DI): Spring passes the dependencies in.
    public HelicopterService(HelicopterRepository helicopterRepository,
                             BookingRepository bookingRepository,
                             TranslationService translationService) {
        this.helicopterRepository = helicopterRepository;
        this.bookingRepository = bookingRepository;
        this.translationService = translationService;
    }

    public List<Helicopter> findAll(String lang) {
        List<Helicopter> list = helicopterRepository.findAll();
        translationService.localize(list, TranslationService.HELICOPTER, lang);
        return list;
    }

    public List<Helicopter> findForRent(String lang) {
        return findAll(lang).stream().filter(h -> h.isForRent() && h.isAvailable()).collect(Collectors.toList());
    }

    public List<Helicopter> findForSale(String lang) {
        return findAll(lang).stream().filter(h -> h.isForSale() && h.isAvailable()).collect(Collectors.toList());
    }

    public Helicopter get(Long id, String lang) {
        Helicopter h = helicopterRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Helicopter", id));
        translationService.localize(h, TranslationService.HELICOPTER, lang);
        return h;
    }

    public Helicopter save(Helicopter h, Map<String, String> params) {
        validate(h);
        helicopterRepository.save(h);
        translationService.saveFromParams(TranslationService.HELICOPTER, h.getId(), params, List.of("description"));
        return h;
    }

    public void delete(Long id) {
        helicopterRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Helicopter", id));
        if (bookingRepository.countByHelicopterId(id) > 0) {
            throw new ValidationException("This helicopter has bookings and cannot be deleted. Mark it as not available instead.");
        }
        helicopterRepository.deleteById(id);
        translationService.deleteAll(TranslationService.HELICOPTER, id);
    }

    private void validate(Helicopter h) {
        if (isBlank(h.getBrand()) || isBlank(h.getModel())) {
            throw new ValidationException("Brand and model are required.");
        }
        int maxYear = Year.now().getValue() + 1;
        if (h.getProductionYear() < 1950 || h.getProductionYear() > maxYear) {
            throw new ValidationException("Production year must be between 1950 and " + maxYear + ".");
        }
        if (h.getSeats() < 1 || h.getSeats() > 40) {
            throw new ValidationException("Seats must be between 1 and 40.");
        }
        if (h.getRangeKm() < 0 || h.getCruiseSpeedKmh() < 0) {
            throw new ValidationException("Range and speed cannot be negative.");
        }
        if (!h.isForRent() && !h.isForSale()) {
            throw new ValidationException("Choose at least one option: for rent or for sale.");
        }
        if (h.isForRent() && !isPositive(h.getRentPricePerHour())) {
            throw new ValidationException("Rent price per hour must be greater than zero.");
        }
        if (h.isForSale() && !isPositive(h.getSalePrice())) {
            throw new ValidationException("Sale price must be greater than zero.");
        }
        if (!h.isForRent()) {
            h.setRentPricePerHour(null);
        }
        if (!h.isForSale()) {
            h.setSalePrice(null);
        }
        h.setBrand(h.getBrand().trim());
        h.setModel(h.getModel().trim());
    }

    private boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    private boolean isPositive(BigDecimal value) {
        return value != null && value.compareTo(BigDecimal.ZERO) > 0;
    }
}
