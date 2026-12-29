package resqhub.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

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

    public List<Need> findByDisasterId(int id) throws SQLException {

        String sql = SELECT_NEEDS +
                    " WHERE n.disaster_id=?" +
                    NEWEST_FIRST;
        List<Need> needs = new ArrayList<>();

        try (Connection con = DB.getConnection();
            PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    needs.add(mapNeed(rs));
                }
            }
        }
        return needs;
    }

    /** A need of the given organization with its delivery times, or null if there is none. */
    public Need findOwned(int id, int organizationId) throws SQLException {

        try (Connection con = DB.getConnection()) {
            return findOwned(con, id, organizationId);
        }
    }

    private Need findOwned(Connection con, int id, int organizationId) throws SQLException {

        String sql = SELECT_NEEDS + " WHERE n.id = ? AND n.organization_id = ?" + NEWEST_FIRST;

        try (PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.setInt(2, organizationId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                Need need = mapNeed(rs);
                need.setAvailableSlots(findTimeSlots(con, id));
                return need;
            }
        }
    }

    private List<TimeSlot> findTimeSlots(Connection con, int needId) throws SQLException {

        List<TimeSlot> slots = new ArrayList<>();
        String sql = "SELECT id, datetime FROM timeslot WHERE need_id = ? ORDER BY datetime";

        try (PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setInt(1, needId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    slots.add(new TimeSlot(rs.getInt("id"), rs.getTimestamp("datetime").toLocalDateTime(), needId));
                }
            }
        }

        return slots;
    }

    /**
     * Saves an edited need and its new delivery times together.
     * Upcoming times that contributors have not chosen are replaced by the new ones;
     * times that already have an offer are kept.
     * Throws IllegalArgumentException if the offers so far don't allow the edit.
     */
    public void update(Need need) throws SQLException {

        try (Connection con = DB.getConnection()) {

            con.setAutoCommit(false);

            try {
                // Offers must lock the same row before they are saved, so none can arrive
                // between the check and the update
                lockNeed(con, need.getId());
                Need saved = findOwned(con, need.getId(), need.getOrgId());
                if (saved == null) {
                    throw new SQLException("Need " + need.getId() + " does not exist any more");
                }
                saved.checkEditAllowed(need);

                updateNeed(con, need);
                deleteFreeTimeSlots(con, need.getId());
                insertTimeSlots(con, need.getId(), newTimeSlots(con, need));
                con.commit();
            } catch (SQLException | IllegalArgumentException e) {
                con.rollback();
                throw e;
            }
        }
    }

    /** Makes other transactions that lock this need wait until the current one ends. */
    private void lockNeed(Connection con, int needId) throws SQLException {

        String sql = "SELECT id FROM need WHERE id = ? FOR UPDATE";

        try (PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setInt(1, needId);
            stmt.executeQuery();
        }
    }

    private void updateNeed(Connection con, Need need) throws SQLException {

        String sql = "UPDATE need"
            + " SET title = ?, unit = ?, category = ?, quantity = ?, location = ?, description = ?, disaster_id = ?"
            + " WHERE id = ? AND organization_id = ?";

        try (PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setString(1, need.getTitle());
            stmt.setString(2, need.getUnit());
            stmt.setString(3, need.getCategory().getDisplayName());
            stmt.setDouble(4, need.getRequiredQuantity());
            stmt.setString(5, need.getDeliveryLocation());
            stmt.setString(6, need.getDescription());
            stmt.setInt(7, need.getDisasterId());
            stmt.setInt(8, need.getId());
            stmt.setInt(9, need.getOrgId());
            stmt.executeUpdate();
        }
    }

    /** Deletes the upcoming times of a need that no pledge points to. */
    private void deleteFreeTimeSlots(Connection con, int needId) throws SQLException {

        String sql = "DELETE FROM timeslot WHERE need_id = ? AND datetime > ?"
            + " AND NOT EXISTS (SELECT 1 FROM pledge p WHERE p.timeslot_id = timeslot.id)";

        try (PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setInt(1, needId);
            stmt.setTimestamp(2, Timestamp.valueOf(LocalDateTime.now()));
            stmt.executeUpdate();
        }
    }

    /** The times of the edited need that are not in the database any more (or yet). */
    private List<TimeSlot> newTimeSlots(Connection con, Need need) throws SQLException {

        Set<LocalDateTime> saved = new HashSet<>();
        for (TimeSlot slot : findTimeSlots(con, need.getId())) {
            saved.add(slot.getDateTime());
        }

        List<TimeSlot> slots = new ArrayList<>();
        for (TimeSlot slot : need.getAvailableSlots()) {
            if (!saved.contains(slot.getDateTime())) {
                slots.add(slot);
            }
        }
        return slots;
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
