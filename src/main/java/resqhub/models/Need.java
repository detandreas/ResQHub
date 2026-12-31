package resqhub.models;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Need {

    private Integer id; // null = not saved in the DB yet
    private String title;
    private String unit;
    private Category category;
    private double requiredQuantity;
    private String deliveryLocation;
    private List<TimeSlot> availableSlots;
    private String description;
    // Foreign Keys
    private Integer orgId;
    private Integer disasterId;
    // Read-only details from other tables, filled in by NeedDAO
    private String disasterTitle;
    private DisasterType disasterType;
    private String organizationName;
    private double receivedQuantity; // delivered by contributors
    private double pendingQuantity;  // pledged but not delivered yet

    /** Creates a new Need that is not yet stored in the DB. */
    public Need(String title, String unit, Category category, double requiredQuantity,
                String deliveryLocation, List<TimeSlot> availableSlots, String description,
                Integer orgId, Integer disasterId) {
        this(null, title, unit, category, requiredQuantity, deliveryLocation, availableSlots,
            description, orgId, disasterId);
    }

    /** Creates a Need loaded from the DB. */
    public Need(Integer id, String title, String unit, Category category, double requiredQuantity,
                String deliveryLocation, List<TimeSlot> availableSlots, String description,
                Integer orgId, Integer disasterId) {
        this.id = id;
        this.title = title;
        this.unit = unit;
        this.category = category;
        this.requiredQuantity = requiredQuantity;
        this.deliveryLocation = deliveryLocation;
        setAvailableSlots(availableSlots);
        this.description = description;
        this.orgId = orgId;
        this.disasterId = disasterId;
    }

    // --- getters ---
    public Integer getId() { return id; }
    public String getTitle() { return title; }
    public String getUnit() { return unit; }
    public Category getCategory() { return category; }
    public double getRequiredQuantity() { return requiredQuantity; }
    public String getDeliveryLocation() { return deliveryLocation; }
    public List<TimeSlot> getAvailableSlots() { return availableSlots; }
    public String getDescription() { return description; }
    public Integer getOrgId() { return orgId; }
    public Integer getDisasterId() { return disasterId; }
    public String getDisasterTitle() { return disasterTitle; }
    public DisasterType getDisasterType() { return disasterType; }
    public String getOrganizationName() { return organizationName; }
    public double getReceivedQuantity() { return receivedQuantity; }
    public double getPendingQuantity() { return pendingQuantity; }

    /** The delivery times that have not passed yet. */
    public List<TimeSlot> getUpcomingSlots() {
        LocalDateTime now = LocalDateTime.now();
        List<TimeSlot> upcoming = new ArrayList<>();
        for (TimeSlot slot : availableSlots) {
            if (slot.getDateTime().isAfter(now)) {
                upcoming.add(slot);
            }
        }
        return upcoming;
    }

    // --- calculated from the pledges ---
    /** Quantity that contributors can still pledge. */
    public double getRemainingQuantity() {
        return Math.max(0, requiredQuantity - receivedQuantity - pendingQuantity);
    }

    /** Share of the required quantity that has been delivered, from 0 to 100. */
    public int getReceivedPercent() {
        return (int) Math.min(100, Math.round(100 * receivedQuantity / requiredQuantity));
    }

    /** "completed" when everything is delivered, "pledged" when nothing is left to pledge, else "available". */
    public String getStatus() {
        if (receivedQuantity >= requiredQuantity) {
            return "completed";
        }
        return getRemainingQuantity() == 0 ? "pledged" : "available";
    }

    // --- setters ---
    public void setId(Integer id) { this.id = id; }
    public void setTitle(String title) { this.title = title; }
    public void setUnit(String unit) { this.unit = unit; }
    public void setCategory(Category category) { this.category = category; }
    public void setRequiredQuantity(double requiredQuantity) { this.requiredQuantity = requiredQuantity; }
    public void setDeliveryLocation(String deliveryLocation) { this.deliveryLocation = deliveryLocation; }
    public void setDescription(String description) { this.description = description; }
    public void setOrgId(Integer orgId) { this.orgId = orgId; }
    public void setDisasterId(Integer disasterId) { this.disasterId = disasterId; }
    public void setDisasterTitle(String disasterTitle) { this.disasterTitle = disasterTitle; }
    public void setDisasterType(DisasterType disasterType) { this.disasterType = disasterType; }
    public void setOrganizationName(String organizationName) { this.organizationName = organizationName; }
    public void setReceivedQuantity(double receivedQuantity) { this.receivedQuantity = receivedQuantity; }
    public void setPendingQuantity(double pendingQuantity) { this.pendingQuantity = pendingQuantity; }

    public void setAvailableSlots(List<TimeSlot> availableSlots) {
        this.availableSlots = availableSlots == null ? new ArrayList<TimeSlot>() : availableSlots;
    }
}
