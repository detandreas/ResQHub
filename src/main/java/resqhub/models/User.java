package resqhub.models;

public class User {
    private Integer id;
    private String firstname;
    private String lastname;
    private String username;
    private String email;
    private String phone;
    private String address;
    private String role;
    private Integer organizationId;

    public User(Integer id, String firstname, String lastname,
                String username, String email, String phone,
                String address, String role, Integer organizationId) {
        this.id = id;
        this.firstname = firstname;
        this.lastname = lastname;
        this.username = username;
        this.email = email;
        this.phone = phone;
        this.address = address;
        this.role = role;
        this.organizationId = organizationId;
    }

    public Integer getId() { return id; }
    public String getFirstname() { return firstname; }
    public String getLastname() { return lastname; }
    public String getUsername() { return username; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getAddress() { return address; }
    public String getRole() { return role; }
    public Integer getOrganizationId() { return organizationId; }

    /** True if the user manages an organization, so they can open its dashboard and publish needs. */
    public boolean isOrganizationRepresentative() {
        return "organization representative".equals(role) && organizationId != null;
    }

    public void setId(Integer id) { this.id = id; }
    public void setFirstname(String firstname) { this.firstname = firstname; }
    public void setLastname(String lastname) { this.lastname = lastname; }
    public void setUsername(String username) { this.username = username; }
    public void setEmail(String email) { this.email = email; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setAddress(String address) { this.address = address; }
    public void setRole(String role) { this.role = role; }
    public void setOrganizationId(Integer organizationId) { this.organizationId = organizationId; }
}
