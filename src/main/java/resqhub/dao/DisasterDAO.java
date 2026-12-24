package resqhub.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import resqhub.models.Disaster;
import resqhub.models.DisasterType;

public class DisasterDAO {

    public List<Disaster> findAll() throws SQLException {

        String sql = "SELECT * FROM disaster ORDER BY title";
        List<Disaster> disasters = new ArrayList<>();

        try (Connection con = DB.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                disasters.add(mapDisaster(rs));
            }
        }

        return disasters;
    }

    public Disaster findById(int id) throws SQLException {

        String sql = "SELECT * FROM disaster WHERE id=?";

        try (Connection con = DB.getConnection();
            PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setInt(1, id);

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return mapDisaster(rs);
            }
        }
        return null;
    }

    /** The disasters an organization takes part in, so the ones it can publish needs for. */
    public List<Disaster> findByOrganization(int organizationId) throws SQLException {

        String sql = "SELECT d.* FROM disaster d"
            + " JOIN organization_disaster od ON od.disaster_id = d.id"
            + " WHERE od.organization_id = ?"
            + " ORDER BY d.title";
        List<Disaster> disasters = new ArrayList<>();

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

    public List<Disaster> findAllWithCounts() throws SQLException {

        String sql = "SELECT d.*, " +
                        "COUNT(DISTINCT n.organization_id) AS organizations, " +
                        "COUNT(n.id) AS published_requests, " +
                        "COUNT(CASE WHEN n.quantity > COALESCE(p.pledged, 0) THEN 1 END) AS open_needs " +
                    "FROM disaster as d " +
                    "LEFT JOIN need n ON n.disaster_id = d.id " +
                    "LEFT JOIN ( " +
                        "SELECT need_id, SUM(quantity) AS pledged " +
                        "FROM pledge " +
                        "WHERE status IN ('received', 'pending') " +
                        "GROUP BY need_id " +
                    ") p ON p.need_id = n.id " +
                    "GROUP BY d.id " +
                    "ORDER BY d.date DESC";
        List<Disaster> disasters = new ArrayList<>();

        try (Connection con = DB.getConnection();
            Statement stmt = con.createStatement()) {

            try (ResultSet rs = stmt.executeQuery(sql)) {
                while (rs.next()) {
                    Disaster d = mapDisaster(rs);
                    d.setOrganizationCount(rs.getInt("organizations"));
                    d.setPublishedRequestCount(rs.getInt("published_requests"));
                    d.setOpenNeedCount(rs.getInt("open_needs"));
                    disasters.add(d);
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
