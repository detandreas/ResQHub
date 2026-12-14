package resqhub.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.HashSet;
import java.util.Set;
import java.time.LocalDateTime;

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

    /** Loads an owned need and its delivery times. */
    public Need findOwned(int id, int organizationId) throws SQLException {
        try (Connection con = DB.getConnection();
             PreparedStatement stmt = con.prepareStatement(SELECT_NEEDS
                 + " WHERE n.id = ? AND n.organization_id = ?" + NEWEST_FIRST)) {
            stmt.setInt(1, id);
            stmt.setInt(2, organizationId);
            Need need;
            try (ResultSet rs = stmt.executeQuery()) {
                if (!rs.next()) return null;
                need = mapNeed(rs);
            }
            try (PreparedStatement times = con.prepareStatement(
                    "SELECT datetime FROM timeslot WHERE need_id = ? ORDER BY datetime")) {
                times.setInt(1, id);
                try (ResultSet rs = times.executeQuery()) {
                    while (rs.next()) {
                        need.getAvailableSlots().add(new TimeSlot(rs.getTimestamp("datetime").toLocalDateTime(), id));
                    }
                }
            }
            return need;
        }
    }

    /** Updates an owned need and reconciles slots without deleting referenced slots. */
    public void update(Need need) throws SQLException {
        try (Connection con = DB.getConnection()) {
            con.setAutoCommit(false);
            try {
                int id = need.getId();
                String oldUnit, oldCategory, oldLocation;
                int oldDisaster;
                try (PreparedStatement stmt = con.prepareStatement(
                        "SELECT * FROM need WHERE id = ? AND organization_id = ? FOR UPDATE")) {
                    stmt.setInt(1, id);
                    stmt.setInt(2, need.getOrgId());
                    try (ResultSet rs = stmt.executeQuery()) {
                        if (!rs.next()) throw new IllegalArgumentException("This need does not belong to your organization.");
                        oldUnit = rs.getString("unit");
                        oldCategory = rs.getString("category");
                        oldLocation = rs.getString("location");
                        oldDisaster = rs.getInt("disaster_id");
                    }
                }
                double committed = 0;
                Set<Integer> referenced = new HashSet<>();
                boolean pending = false;
                try (PreparedStatement stmt = con.prepareStatement(
                        "SELECT timeslot_id, quantity, status FROM pledge WHERE need_id = ? FOR UPDATE")) {
                    stmt.setInt(1, id);
                    try (ResultSet rs = stmt.executeQuery()) {
                        while (rs.next()) {
                            referenced.add(rs.getInt("timeslot_id"));
                            String status = rs.getString("status");
                            if ("pending".equalsIgnoreCase(status) || "received".equalsIgnoreCase(status)) {
                                committed += rs.getDouble("quantity");
                            }
                            if ("pending".equalsIgnoreCase(status)) pending = true;
                        }
                    }
                }
                if (need.getRequiredQuantity() < committed)
                    throw new IllegalArgumentException("Required quantity cannot go below " + committed + " already received or pledged.");
                if (committed > 0 && (!oldUnit.equals(need.getUnit())
                        || !oldCategory.equalsIgnoreCase(need.getCategory().getDisplayName())
                        || oldDisaster != need.getDisasterId()))
                    throw new IllegalArgumentException("Disaster event, category and unit cannot change while aid is received or pledged.");
                if (pending && !oldLocation.equals(need.getDeliveryLocation()))
                    throw new IllegalArgumentException("Delivery / meeting point cannot change while offers are pending.");

                LocalDateTime now = LocalDateTime.now();
                Set<LocalDateTime> requested = new HashSet<>();
                for (TimeSlot slot : need.getAvailableSlots()) requested.add(slot.getDateTime());
                Set<LocalDateTime> existing = new HashSet<>();
                List<Integer> remove = new ArrayList<>();
                try (PreparedStatement stmt = con.prepareStatement(
                        "SELECT id, datetime FROM timeslot WHERE need_id = ? FOR UPDATE")) {
                    stmt.setInt(1, id);
                    try (ResultSet rs = stmt.executeQuery()) {
                        while (rs.next()) {
                            int slotId = rs.getInt("id");
                            LocalDateTime time = rs.getTimestamp("datetime").toLocalDateTime();
                            existing.add(time);
                            if (!requested.contains(time) && time.isAfter(now)) {
                                if (referenced.contains(slotId))
                                    throw new IllegalArgumentException("Available delivery times must retain dates and times with existing offers.");
                                remove.add(slotId);
                            }
                        }
                    }
                }
                for (LocalDateTime time : requested) {
                    if (!time.isAfter(now))
                        throw new IllegalArgumentException("Delivery times must be in the future.");
                }
                try (PreparedStatement stmt = con.prepareStatement(
                        "UPDATE need SET title=?, unit=?, category=?, quantity=?, location=?, description=?, disaster_id=?"
                        + " WHERE id=? AND organization_id=?")) {
                    stmt.setString(1, need.getTitle());
                    stmt.setString(2, need.getUnit());
                    stmt.setString(3, need.getCategory().getDisplayName());
                    stmt.setDouble(4, need.getRequiredQuantity());
                    stmt.setString(5, need.getDeliveryLocation());
                    stmt.setString(6, need.getDescription());
                    stmt.setInt(7, need.getDisasterId());
                    stmt.setInt(8, id);
                    stmt.setInt(9, need.getOrgId());
                    stmt.executeUpdate();
                }
                try (PreparedStatement stmt = con.prepareStatement("DELETE FROM timeslot WHERE id=? AND need_id=?")) {
                    for (Integer slotId : remove) {
                        stmt.setInt(1, slotId);
                        stmt.setInt(2, id);
                        stmt.executeUpdate();
                    }
                }
                List<TimeSlot> additions = new ArrayList<>();
                for (LocalDateTime time : requested) {
                    if (!existing.contains(time)) additions.add(new TimeSlot(time, id));
                }
                insertTimeSlots(con, id, additions);
                con.commit();
            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        }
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
