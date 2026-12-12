package resqhub.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import resqhub.models.Category;
import resqhub.models.DisasterType;
import resqhub.models.Need;
import resqhub.models.TimeSlot;

public class NeedDAO {

    /** Every need with its disaster, its organization and how much has been pledged so far. */
    private static final String SELECT_NEEDS =
        "SELECT n.*, d.title AS disaster_title, d.type AS disaster_type, o.name AS organization_name,"
        + " SUM(CASE WHEN p.status = 'received' THEN p.quantity END) AS received_quantity,"
        + " SUM(CASE WHEN p.status = 'pending' THEN p.quantity END) AS pending_quantity"
        + " FROM need n"
        + " JOIN disaster d ON d.id = n.disaster_id"
        + " JOIN organization o ON o.id = n.organization_id"
        + " LEFT JOIN pledge p ON p.need_id = n.id";

    private static final String NEWEST_FIRST = " GROUP BY n.id ORDER BY n.id DESC";

    public List<Need> findAll() throws SQLException {

        List<Need> needs = new ArrayList<>();
        String sql = SELECT_NEEDS + NEWEST_FIRST;

        try (Connection con = DB.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                needs.add(mapNeed(rs));
            }
        }

        return needs;
    }

    public List<Need> findByOrganization(int organizationId) throws SQLException {

        List<Need> needs = new ArrayList<>();
        String sql = SELECT_NEEDS + " WHERE n.organization_id = ?" + NEWEST_FIRST;

        try (Connection con = DB.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setInt(1, organizationId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    needs.add(mapNeed(rs));
                }
            }
        }

        return needs;
    }

    /** Saves a need and its delivery times together: if one insert fails, nothing is saved. */
    public void insert(Need need) throws SQLException {

        try (Connection con = DB.getConnection()) {

            con.setAutoCommit(false);

            try {
                int needId = insertNeed(con, need);
                insertTimeSlots(con, needId, need.getAvailableSlots());
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    /** Returns the id that the database gave to the new need. */
    private int insertNeed(Connection con, Need need) throws SQLException {

        String sql = "INSERT INTO need"
            + " (title, unit, category, quantity, location, description, organization_id, disaster_id)"
            + " VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, need.getTitle());
            stmt.setString(2, need.getUnit());
            stmt.setString(3, need.getCategory().getDisplayName());
            stmt.setDouble(4, need.getRequiredQuantity());
            stmt.setString(5, need.getDeliveryLocation());
            stmt.setString(6, need.getDescription());
            stmt.setInt(7, need.getOrgId());
            stmt.setInt(8, need.getDisasterId());
            stmt.executeUpdate();

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                keys.next();
                return keys.getInt(1);
            }
        }
    }

    private void insertTimeSlots(Connection con, int needId, List<TimeSlot> slots) throws SQLException {

        String sql = "INSERT INTO timeslot (need_id, datetime) VALUES (?, ?)";

        try (PreparedStatement stmt = con.prepareStatement(sql)) {
            for (TimeSlot slot : slots) {
                stmt.setInt(1, needId);
                stmt.setTimestamp(2, Timestamp.valueOf(slot.getDateTime()));
                stmt.executeUpdate();
            }
        }
    }

    private Need mapNeed(ResultSet rs) throws SQLException {

        Need need = new Need(
            rs.getInt("id"),
            rs.getString("title"),
            rs.getString("unit"),
            Category.valueOf(rs.getString("category").toUpperCase()),
            rs.getDouble("quantity"),
            rs.getString("location"),
            null,
            rs.getString("description"),
            rs.getInt("organization_id"),
            rs.getInt("disaster_id")
        );
        need.setDisasterTitle(rs.getString("disaster_title"));
        need.setDisasterType(DisasterType.fromDisplayName(rs.getString("disaster_type")));
        need.setOrganizationName(rs.getString("organization_name"));
        // Both are 0 when nothing has been pledged: getDouble turns NULL into 0
        need.setReceivedQuantity(rs.getDouble("received_quantity"));
        need.setPendingQuantity(rs.getDouble("pending_quantity"));
        return need;
    }
}
