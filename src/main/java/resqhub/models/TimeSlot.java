package resqhub.models;

import java.time.LocalDateTime;

public class TimeSlot {
    private Integer id; // null = not saved in the DB yet
    private LocalDateTime dateTime;
    // Foreign key(s)
    private Integer needId;

    /** Creates a new TimeSlot that is not yet stored in the DB. */
    public TimeSlot(LocalDateTime dateTime, Integer needId) {
        this(null, dateTime, needId);
    }

    /** Creates a TimeSlot loaded from the DB. */
    public TimeSlot(Integer id, LocalDateTime dateTime, Integer needId) {
        this.id = id;
        this.dateTime = dateTime;
        this.needId = needId;
    }

    // --- getters ---
    public Integer getId() { return id; }
    public LocalDateTime getDateTime() { return dateTime; }
    public Integer getNeedId() { return needId; }

    // --- setters ---
    public void setId(Integer id) { this.id = id; }
    public void setDateTime(LocalDateTime dateTime) { this.dateTime = dateTime; }
    public void setNeedId(Integer needId) { this.needId = needId; }
}
