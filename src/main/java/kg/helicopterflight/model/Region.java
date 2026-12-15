package kg.helicopterflight.model;

import java.util.Objects;

public class Region extends Localized {

    private Long id;
    private String code;
    private String imageUrl;

    @Override
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public String getName() { return text("name"); }

    /** Photo of the region, or a nice placeholder if the admin did not add one. */
    public String getImage() {
        return (imageUrl == null || imageUrl.isBlank()) ? "/images/placeholder-mountain.svg" : imageUrl;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Region other = (Region) o;
        return id != null && Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() { return Objects.hash(id); }

    @Override
    public String toString() { return "Region{id=" + id + ", code='" + code + "'}"; }
}
