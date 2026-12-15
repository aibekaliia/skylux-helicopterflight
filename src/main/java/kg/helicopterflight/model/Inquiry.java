package kg.helicopterflight.model;

import java.time.LocalDateTime;
import java.util.Objects;

/** A request from a visitor: consultation, buy request, rent or tour question. The admin answers it. */
public class Inquiry {

    private Long id;
    private Long userId;
    private InquiryType type = InquiryType.CONSULTATION;
    private String fullName;
    private String email;
    private String phone;
    private String message;
    private int adults = 1;
    private int children;
    private String preferredDates;
    private Long helicopterId;
    private Long tourId;
    private InquiryStatus status = InquiryStatus.NEW;
    private LocalDateTime createdAt = LocalDateTime.now();
    private String subject; // what the request is about, filled by the service

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public InquiryType getType() { return type; }
    public void setType(InquiryType type) { this.type = type; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public int getAdults() { return adults; }
    public void setAdults(int adults) { this.adults = adults; }
    public int getChildren() { return children; }
    public void setChildren(int children) { this.children = children; }
    public String getPreferredDates() { return preferredDates; }
    public void setPreferredDates(String preferredDates) { this.preferredDates = preferredDates; }
    public Long getHelicopterId() { return helicopterId; }
    public void setHelicopterId(Long helicopterId) { this.helicopterId = helicopterId; }
    public Long getTourId() { return tourId; }
    public void setTourId(Long tourId) { this.tourId = tourId; }
    public InquiryStatus getStatus() { return status; }
    public void setStatus(InquiryStatus status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Inquiry other = (Inquiry) o;
        return id != null && Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() { return Objects.hash(id); }

    @Override
    public String toString() { return "Inquiry{id=" + id + ", type=" + type + ", status=" + status + "}"; }
}
