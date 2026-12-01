package resqhub.models;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

public class Need {

    private Integer id; // null = not persisted yet
    private String title;
    private Category category;
    private double requiredQuantity;
    private double receivedQuantity;
    private String unit;
    private String deliveryLocation;
    private List<LocalDateTime> availableSlots;
    private String notes;

    /** Creates a new Need that is not yet stored in the DB (receivedQuantity = 0). */
    public Need(String title, Category category, double requiredQuantity, String unit,
                String deliveryLocation, List<LocalDateTime> availableSlots, String notes) {
        this(null, title, category, requiredQuantity, 0, unit, deliveryLocation, availableSlots, notes);
    }

    /** Reconstructs a Need loaded from the DB. */
    public Need(Integer id, String title, Category category, double requiredQuantity,
                double receivedQuantity, String unit, String deliveryLocation,
                List<LocalDateTime> availableSlots, String notes) {
        this.id = id;
        setTitle(title);
        setCategory(category);
        setRequiredQuantity(requiredQuantity);
        setReceivedQuantity(receivedQuantity);
        setUnit(unit);
        setDeliveryLocation(deliveryLocation);
        setAvailableSlots(availableSlots);
        setNotes(notes);
    }

    // --- domain behaviour ---
    public void addReceived(double quantity) {
        if (quantity <= 0) throw new IllegalArgumentException("quantity must be > 0");
        this.receivedQuantity += quantity;
    }

    public double getRemainingQuantity() {
        return Math.max(0, requiredQuantity - receivedQuantity);
    }

    public boolean isFulfilled() {
        return receivedQuantity >= requiredQuantity;
    }

    /** Called by the DAO after INSERT. */
    public void assignId(int id) {
        if (this.id != null) throw new IllegalStateException("id already assigned");
        this.id = id;
    }

    // --- getters ---
    public Integer getId() { return id; }
    public String getTitle() { return title; }
    public Category getCategory() { return category; }
    public double getRequiredQuantity() { return requiredQuantity; }
    public double getReceivedQuantity() { return receivedQuantity; }
    public String getUnit() { return unit; }
    public String getDeliveryLocation() { return deliveryLocation; }
    public List<LocalDateTime> getAvailableSlots() { return availableSlots; }
    public String getNotes() { return notes; }

    // --- setters ---
    public void setId(Integer id) { this.id = id; }

    public void setTitle(String title) {
        this.title = Objects.requireNonNull(title, "title");
    }

    public void setCategory(Category category) {
        this.category = Objects.requireNonNull(category, "category");
    }

    public void setRequiredQuantity(double requiredQuantity) {
        if (requiredQuantity <= 0) throw new IllegalArgumentException("requiredQuantity must be > 0");
        this.requiredQuantity = requiredQuantity;
    }

    public void setReceivedQuantity(double receivedQuantity) {
        if (receivedQuantity < 0) throw new IllegalArgumentException("receivedQuantity must be >= 0");
        this.receivedQuantity = receivedQuantity;
    }

    public void setUnit(String unit) {
        this.unit = Objects.requireNonNull(unit, "unit");
    }

    public void setDeliveryLocation(String deliveryLocation) {
        this.deliveryLocation = Objects.requireNonNull(deliveryLocation, "deliveryLocation");
    }

    public void setAvailableSlots(List<LocalDateTime> availableSlots) {
        this.availableSlots = availableSlots == null ? List.of() : List.copyOf(availableSlots);
    }

    public void setNotes(String notes) { this.notes = notes; }
}
