package kg.helicopterflight.model;

import java.util.Objects;

/**
 * Abstract base class of all vehicles (OOP: abstraction + inheritance).
 * Helicopter extends it. It is also Localized, so it can have a description in many languages.
 */
public abstract class Vehicle extends Localized {

    private Long id;
    private String brand;
    private String model;
    private int productionYear;

    /** Every subclass says what kind of vehicle it is (polymorphism). */
    public abstract String getTypeName();

    public String getFullName() {
        return brand + " " + model;
    }

    @Override
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }
    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }
    public int getProductionYear() { return productionYear; }
    public void setProductionYear(int productionYear) { this.productionYear = productionYear; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Vehicle other = (Vehicle) o;
        return id != null && Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() { return Objects.hash(id); }

    @Override
    public String toString() {
        return getTypeName() + "{id=" + id + ", " + getFullName() + ", year=" + productionYear + "}";
    }
}
