package kg.helicopterflight.service;

import kg.helicopterflight.exception.ResourceNotFoundException;
import kg.helicopterflight.exception.ValidationException;
import kg.helicopterflight.model.Inquiry;
import kg.helicopterflight.model.InquiryStatus;
import kg.helicopterflight.model.InquiryType;
import kg.helicopterflight.repository.InquiryRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.regex.Pattern;

/** Requests from visitors (consultation, buy request, rent or tour question). */
@Service
public class InquiryService {

    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private final InquiryRepository inquiryRepository;
    private final HelicopterService helicopterService;
    private final TourService tourService;

    public InquiryService(InquiryRepository inquiryRepository,
                          HelicopterService helicopterService,
                          TourService tourService) {
        this.inquiryRepository = inquiryRepository;
        this.helicopterService = helicopterService;
        this.tourService = tourService;
    }

    public Inquiry create(Inquiry inquiry) {
        String name = inquiry.getFullName() == null ? "" : inquiry.getFullName().trim();
        String email = inquiry.getEmail() == null ? "" : inquiry.getEmail().trim();
        if (name.length() < 2) {
            throw new ValidationException("Please enter your name.");
        }
        if (!EMAIL.matcher(email).matches()) {
            throw new ValidationException("Please enter a valid email address.");
        }
        if (inquiry.getAdults() < 1 || inquiry.getAdults() > 40 || inquiry.getChildren() < 0 || inquiry.getChildren() > 40) {
            throw new ValidationException("Please check the number of adults and children.");
        }
        if (inquiry.getMessage() != null && inquiry.getMessage().length() > 2000) {
            throw new ValidationException("The message is too long (maximum 2000 characters).");
        }
        if (inquiry.getType() == InquiryType.BUY && inquiry.getHelicopterId() == null) {
            throw new ValidationException("Please choose a helicopter.");
        }
        inquiry.setFullName(name);
        inquiry.setEmail(email);
        inquiry.setStatus(InquiryStatus.NEW);
        return inquiryRepository.save(inquiry);
    }

    /** All requests for the admin. Each request gets a subject: the helicopter or tour it is about. */
    public List<Inquiry> findAll() {
        List<Inquiry> list = inquiryRepository.findAll();
        for (Inquiry q : list) {
            try {
                if (q.getHelicopterId() != null) {
                    q.setSubject(helicopterService.get(q.getHelicopterId(), "en").getFullName());
                } else if (q.getTourId() != null) {
                    q.setSubject(tourService.get(q.getTourId(), "en").getTitle());
                }
            } catch (ResourceNotFoundException ex) {
                q.setSubject("(deleted)");
            }
        }
        return list;
    }

    public void changeStatus(Long id, InquiryStatus status) {
        inquiryRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Inquiry", id));
        inquiryRepository.updateStatus(id, status);
    }
}
