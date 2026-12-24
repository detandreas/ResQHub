package resqhub.dao;

import resqhub.models.Organization;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrganizationDAO {

    public List<Organization> findByDisasterId(int id) throws SQLException {

        String sql = "SELECT DISTINCT o.* " +
                    "FROM organization o " +
                    "JOIN need n on n.organization_id = o.id " +
                    "WHERE n.disaster_id=? " +
                    "ORDER BY o.name";
        List<Organization> organizations = new ArrayList<>();

        try (Connection con = DB.getConnection();
            PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    organizations.add(mapOrganization(rs));
                }
            }
        }
        return organizations;
    }

    public Organization findById(int id) throws SQLException {

        String sql = "SELECT * FROM organization WHERE id = ?";

        try (Connection con = DB.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapOrganization(rs);
                }
            }
        }

        return null;
    }

    public Organization findByName(String name) throws SQLException {

        String sql = "SELECT * FROM organization WHERE name = ?";

        try (Connection con = DB.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setString(1, name);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapOrganization(rs);
                }
            }
        }

        return null;
    }

    public List<Organization> findAll() throws SQLException {

        List<Organization> organizations = new ArrayList<>();
        String sql = "SELECT * FROM organization ORDER BY name";

        try (Connection con = DB.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                organizations.add(mapOrganization(rs));
            }
        }

        return organizations;
    }

    private Organization mapOrganization(ResultSet rs)
            throws SQLException {

        return new Organization(
            rs.getInt("id"),
            rs.getString("name"),
            rs.getString("email"),
            rs.getString("phone"),
            rs.getString("address"),
            rs.getString("working_hours")
        );
    }
}
