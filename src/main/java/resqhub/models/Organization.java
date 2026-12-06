package resqhub.models;

public class Organization {

    private Integer id;
    private String name;
    private String email;
    private String phone;
    private String address;
    private String workingHours;

    public Organization(Integer id, String name, String email,
                        String phone, String address, String workingHours) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.address = address;
        this.workingHours = workingHours;
    }

    // --- getters ---
    public Integer getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getAddress() { return address; }
    public String getWorkingHours() { return workingHours; }

    // --- setters ---
    public void setId(Integer id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setEmail(String email) { this.email = email; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setAddress(String address) { this.address = address; }
    public void setWorkingHours(String workingHours) {
        this.workingHours = workingHours;
    }
}
