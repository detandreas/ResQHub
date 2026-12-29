package resqhub.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;

import resqhub.models.Pledge;

public class PledgeDAO {

    /** Counts the pledges for an organization's needs that have the given status, e.g. "pending". */
    public int count(int organizationId, String status) throws SQLException {

        String sql = "SELECT COUNT(*) FROM pledge p"
            + " JOIN need n ON n.id = p.need_id"
            + " WHERE n.organization_id = ? AND p.status = ?";

        try (Connection con = DB.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setInt(1, organizationId);
            stmt.setString(2, status);

            try (ResultSet rs = stmt.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    /**
     * Reserves the quantity and inserts a pending pledge in the same transaction.
     * Lock the need first so two concurrent contributors cannot over-pledge.
     * Returns the selected delivery time; the pledge receives its generated id.
     */
    public LocalDateTime insert(Pledge pledge) throws SQLException {
        if (!Double.isFinite(pledge.getQuantity()) || pledge.getQuantity() < 1
                || pledge.getQuantity() != Math.floor(pledge.getQuantity())) {
            throw new IllegalArgumentException("Enter a positive whole quantity.");
        }

        try (Connection con = DB.getConnection()) {
            con.setAutoCommit(false);
            try {
                BigDecimal required = lockNeed(con, pledge.getNeedId());
                BigDecimal available = required.subtract(committedQuantity(con, pledge.getNeedId()));
                if (BigDecimal.valueOf(pledge.getQuantity()).compareTo(available) > 0) {
                    throw new IllegalArgumentException("The available quantity has changed. Choose a smaller quantity.");
                }
                LocalDateTime deliveryTime = lockSlot(con, pledge.getNeedId(), pledge.getTimeslotId());
                int id = insertPending(con, pledge);
                con.commit();
                pledge.setId(id);
                pledge.setStatus("pending");
                return deliveryTime;
            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        }
    }

    private BigDecimal lockNeed(Connection con, int needId) throws SQLException {
        try (PreparedStatement stmt = con.prepareStatement(
                "SELECT quantity FROM need WHERE id = ? FOR UPDATE")) {
            stmt.setInt(1, needId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (!rs.next()) {
                    throw new IllegalArgumentException("This need is no longer available.");
                }
                return rs.getBigDecimal("quantity");
            }
        }
    }

    private BigDecimal committedQuantity(Connection con, int needId) throws SQLException {
        String sql = "SELECT COALESCE(SUM(quantity), 0) FROM pledge"
            + " WHERE need_id = ? AND status IN ('pending', 'received')";
        try (PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setInt(1, needId);
            try (ResultSet rs = stmt.executeQuery()) {
                rs.next();
                return rs.getBigDecimal(1);
            }
        }
    }

    private LocalDateTime lockSlot(Connection con, int needId, int slotId) throws SQLException {
        String sql = "SELECT datetime FROM timeslot WHERE id = ? AND need_id = ? FOR UPDATE";
        try (PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setInt(1, slotId);
            stmt.setInt(2, needId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    LocalDateTime time = rs.getTimestamp("datetime").toLocalDateTime();
                    if (time.isAfter(LocalDateTime.now())) {
                        return time;
                    }
                }
            }
        }
        throw new IllegalArgumentException("Choose a valid future delivery time for this need.");
    }

    private int insertPending(Connection con, Pledge pledge) throws SQLException {
        String sql = "INSERT INTO pledge (datetime, quantity, status, contributor_fullname,"
            + " contributor_email, contributor_phone, need_id, citizen_id, timeslot_id)"
            + " VALUES (?, ?, 'pending', ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setTimestamp(1, Timestamp.valueOf(pledge.getDateTime()));
            stmt.setBigDecimal(2, BigDecimal.valueOf(pledge.getQuantity()));
            stmt.setString(3, pledge.getContributorFullname());
            stmt.setString(4, pledge.getContributorEmail());
            stmt.setString(5, pledge.getContributorPhone());
            stmt.setInt(6, pledge.getNeedId());
            stmt.setInt(7, pledge.getCitizenId());
            stmt.setInt(8, pledge.getTimeslotId());
            stmt.executeUpdate();
            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("No id returned for the new pledge.");
                }
                return keys.getInt(1);
            }
        }
    }
}
