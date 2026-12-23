package resqhub.models;

import java.time.LocalDateTime;

public class Disaster {

    private Integer id; // null = not saved in the DB yet
    private String title;
    private LocalDateTime reportedDate;
    private DisasterType type;
    private double latitude;
    private double longitude;
    private String city;
    private String country;
    private String description;
    // Read-Only counts, filled in by DisasterDAO
    private int publishedRequestCount;
    private int openNeedCount;
    private int organizationCount;

    /** Creates a new Disaster that is not yet stored in the DB, reported now. */
    public Disaster(String title, DisasterType type, double latitude, double longitude,
                    String city, String country, String description) {
        this(null, title, LocalDateTime.now(), type, latitude, longitude, city, country, description);
    }

    /** Creates a Disaster loaded from the DB. */
    public Disaster(Integer id, String title, LocalDateTime reportedDate,
                    DisasterType type, double latitude, double longitude,
                    String city, String country, String description) {
        this.id = id;
        this.title = title;
        this.reportedDate = reportedDate;
        this.type = type;
        this.latitude = latitude;
        this.longitude = longitude;
        this.city = city;
        this.country = country;
        this.description = description;
    }

    // --- getters ---
    public Integer getId() { return id; }
    public String getTitle() { return title; }
    public LocalDateTime getReportedDate() { return reportedDate; }
    public DisasterType getType() { return type; }
    public double getLongitude() { return longitude; }
    public double getLatitude() { return latitude; }
    public String getCity() { return city; }
    public String getCountry() { return country; }
    public String getDescription() { return description; }
    public int getPublishedRequestCount() { return publishedRequestCount; }
    public int getOpenNeedCount() { return openNeedCount; }
    public int getOrganizationCount() { return organizationCount; }

    // --- setters ---
    public void setId(Integer id) { this.id = id; }
    public void setTitle(String title) { this.title = title; }
    public void setReportedDate(LocalDateTime reportedDate) { this.reportedDate = reportedDate; }
    public void setType(DisasterType type) { this.type = type; }
    public void setLongitude(double longitude) { this.longitude = longitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }
    public void setCity(String city) { this.city = city; }
    public void setCountry(String country) { this.country = country; }
    public void setDescription(String description) { this.description = description; }
    // used by DisasterDAO
    public void setPublishedRequestCount(int publishedRequestCount) { this.publishedRequestCount = publishedRequestCount; }
    public void setOpenNeedCount(int openNeedCount) { this.openNeedCount = openNeedCount; }
    public void setOrganizationCount(int organizationCount) { this.organizationCount = organizationCount; }
}

