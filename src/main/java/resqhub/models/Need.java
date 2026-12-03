package resqhub.models;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Need {

    private Integer id; // null = not saved in the DB yet
    private String title;
    private Category category;
    private double requiredQuantity;
    private double receivedQuantity;
    private String unit;
    private String deliveryLocation;
    private List<LocalDateTime> availableSlots;
    private String notes;

    /** Creates a new Need that is not yet stored in the DB. */
    public Need(String title, Category category, double requiredQuantity, String unit,
                String deliveryLocation, List<LocalDateTime> availableSlots, String notes) {
        this(null, title, category, requiredQuantity, 0, unit, deliveryLocation, availableSlots, notes);
    }

    /** Creates a Need loaded from the DB. */
    public Need(Integer id, String title, Category category, double requiredQuantity,
                double receivedQuantity, String unit, String deliveryLocation,
                List<LocalDateTime> availableSlots, String notes) {
        this.id = id;
        this.title = title;
        this.category = category;
        this.requiredQuantity = requiredQuantity;
        this.receivedQuantity = receivedQuantity;
        this.unit = unit;
        this.deliveryLocation = deliveryLocation;
        setAvailableSlots(availableSlots);
        this.notes = notes;
    }

    public void addReceived(double quantity) {
        this.receivedQuantity += quantity;
    }

    public double getRemainingQuantity() {
        return Math.max(0, requiredQuantity - receivedQuantity);
    }

    public boolean isFulfilled() {
        return receivedQuantity >= requiredQuantity;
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
    public void setTitle(String title) { this.title = title; }
    public void setCategory(Category category) { this.category = category; }
    public void setRequiredQuantity(double requiredQuantity) { this.requiredQuantity = requiredQuantity; }
    public void setReceivedQuantity(double receivedQuantity) { this.receivedQuantity = receivedQuantity; }
    public void setUnit(String unit) { this.unit = unit; }
    public void setDeliveryLocation(String deliveryLocation) { this.deliveryLocation = deliveryLocation; }
    public void setNotes(String notes) { this.notes = notes; }

    public void setAvailableSlots(List<LocalDateTime> availableSlots) {
        this.availableSlots = availableSlots == null ? new ArrayList<LocalDateTime>() : availableSlots;
    }
}
