package resqhub.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;

import resqhub.models.User;

public class UserDAO {

    /** Returns the user with this email and password, or null if there isn't one. */
    public User authenticate(String email, String password) throws SQLException {

        if (email == null || password == null) {
            return null;
        }

        String sql = "SELECT * FROM user WHERE email = ?";

        try (Connection con = DB.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setString(1, email.trim());

            try (ResultSet rs = stmt.executeQuery()) {
                // Compared here and not in the query, because MySQL ignores upper/lower case
                if (rs.next() && password.equals(rs.getString("password"))) {
                    return mapUser(rs);
                }
            }
        }

        return null;
    }

    public User findUserByEmail(String email) throws SQLException {

        if (email == null) {
            return null;
        }

        String query = "SELECT * FROM user where email=?";
        try (Connection conn = DB.getConnection();
            PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setString(1, email);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapUser(rs);
                }
            }
        }
        return null;
    }

    public void register(User user) throws SQLException, IllegalArgumentException{

        if (user == null) {
            throw new IllegalArgumentException("User must not be null");
        }

        if (findUserByEmail(user.getEmail()) != null) {
            throw new IllegalArgumentException("Email already registered");
        }

        String sql = "INSERT INTO user (firstname, lastname, username, password, email, phone, address, role, organization_id) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DB.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, user.getFirstname());
            stmt.setString(2, user.getLastname());
            stmt.setString(3, user.getUsername());
            stmt.setString(4, user.getPassword());
            stmt.setString(5, user.getEmail());
            stmt.setString(6, user.getPhone());
            stmt.setString(7, user.getAddress());
            stmt.setString(8, user.getRole());
            // avoid the NullPointerException when orgId is null
            if (user.getOrganizationId() != null) {
                stmt.setInt(9, user.getOrganizationId());
            } else {
                stmt.setNull(9, Types.INTEGER);
            }

            // register user
            stmt.executeUpdate();
        }
    }

    private User mapUser(ResultSet rs) throws SQLException {

        int organizationId = rs.getInt("organization_id");
        boolean hasOrganization = !rs.wasNull();

        return new User(
            rs.getInt("id"),
            rs.getString("firstname"),
            rs.getString("lastname"),
            rs.getString("username"),
            rs.getString("password"),
            rs.getString("email"),
            rs.getString("phone"),
            rs.getString("address"),
            rs.getString("role"),
            hasOrganization ? organizationId : null
        );
    }
}
