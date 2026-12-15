package kg.helicopterflight.repository;

import kg.helicopterflight.model.Inquiry;
import kg.helicopterflight.model.InquiryStatus;

import java.util.List;
import java.util.Optional;

public interface InquiryRepository {
    List<Inquiry> findAll();
    Optional<Inquiry> findById(Long id);
    Inquiry save(Inquiry inquiry);
    void updateStatus(Long id, InquiryStatus status);
}
