package resqhub.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import resqhub.models.Disaster;
import resqhub.models.DisasterType;

public class DisasterDAO {

    public List<Disaster> findAll() throws SQLException {

        List<Disaster> disasters = new ArrayList<>();
        String sql = "SELECT * FROM disaster ORDER BY title";

        try (Connection con = DB.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                disasters.add(mapDisaster(rs));
            }
        }

        return disasters;
    }

    /** The disasters an organization takes part in, so the ones it can publish needs for. */
    public List<Disaster> findByOrganization(int organizationId) throws SQLException {

        List<Disaster> disasters = new ArrayList<>();
        String sql = "SELECT d.* FROM disaster d"
            + " JOIN organization_disaster od ON od.disaster_id = d.id"
            + " WHERE od.organization_id = ?"
            + " ORDER BY d.title";

        try (Connection con = DB.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setInt(1, organizationId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    disasters.add(mapDisaster(rs));
                }
            }
        }

        return disasters;
    }

    private Disaster mapDisaster(ResultSet rs) throws SQLException {

        return new Disaster(
            rs.getInt("id"),
            rs.getString("title"),
            rs.getTimestamp("date").toLocalDateTime(),
            DisasterType.fromDisplayName(rs.getString("type")),
            rs.getDouble("latitude"),
            rs.getDouble("longitude"),
            rs.getString("city"),
            rs.getString("country"),
            rs.getString("description")
        );
    }
}
