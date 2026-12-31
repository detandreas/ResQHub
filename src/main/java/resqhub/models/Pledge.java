package resqhub.models;

import java.time.LocalDateTime;

public class Pledge {

    private Integer id;
    private LocalDateTime dateTime;
    private double quantity;
    private String status;
    private String contributorFullname;
    private String contributorEmail;
    private String contributorPhone;
    private Integer needId;
    private Integer citizenId;
    private Integer timeslotId;

    public Pledge(LocalDateTime dateTime, double quantity, String contributorFullname,
                  String contributorEmail, String contributorPhone, Integer needId,
                  Integer citizenId, Integer timeslotId) {
        this(null, dateTime, quantity, "pending", contributorFullname,
            contributorEmail, contributorPhone, needId, citizenId, timeslotId);
    }

    public Pledge(Integer id, LocalDateTime dateTime, double quantity, String status,
                  String contributorFullname, String contributorEmail, String contributorPhone,
                  Integer needId, Integer citizenId, Integer timeslotId) {
        this.id = id;
        this.dateTime = dateTime;
        this.quantity = quantity;
        this.status = status;
        this.contributorFullname = contributorFullname;
        this.contributorEmail = contributorEmail;
        this.contributorPhone = contributorPhone;
        this.needId = needId;
        this.citizenId = citizenId;
        this.timeslotId = timeslotId;
    }

    public Integer getId() { return id; }
    public LocalDateTime getDateTime() { return dateTime; }
    public double getQuantity() { return quantity; }
    public String getStatus() { return status; }
    public String getContributorFullname() { return contributorFullname; }
    public String getContributorEmail() { return contributorEmail; }
    public String getContributorPhone() { return contributorPhone; }
    public Integer getNeedId() { return needId; }
    public Integer getCitizenId() { return citizenId; }
    public Integer getTimeslotId() { return timeslotId; }

    public void setId(Integer id) { this.id = id; }
    public void setStatus(String status) { this.status = status; }
}
