package resqhub.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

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

    private User mapUser(ResultSet rs) throws SQLException {

        int organizationId = rs.getInt("organization_id");
        boolean hasOrganization = !rs.wasNull();

        return new User(
            rs.getInt("id"),
            rs.getString("firstname"),
            rs.getString("lastname"),
            rs.getString("username"),
            rs.getString("email"),
            rs.getString("phone"),
            rs.getString("address"),
            rs.getString("role"),
            hasOrganization ? organizationId : null
        );
    }
}
