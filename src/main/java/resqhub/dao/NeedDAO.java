package resqhub.dao;
import resqhub.models.*;
import java.sql.*;
import java.util.*;

public class NeedDAO {
    public List<Need> getAllNeeds() throws SQLException { return read(null); }
    public List<Need> getNeedsByOrganization(int id) throws SQLException { return read(id); }
    private List<Need> read(Integer org) throws SQLException {
        List<Need> needs = new ArrayList<>();
        String sql = "SELECT * FROM need" + (org == null ? "" : " WHERE organization_id=?") + " ORDER BY id DESC";
        try (Connection c = DB.getConnection(); PreparedStatement s = c.prepareStatement(sql)) {
            if (org != null) s.setInt(1, org);
            try (ResultSet r = s.executeQuery()) {
                while (r.next()) {
                    Category category = Category.valueOf(r.getString("category").toUpperCase(Locale.ROOT));
                    needs.add(new Need(r.getInt("id"), r.getString("title"), r.getString("unit"), category,
                        r.getDouble("quantity"), r.getString("location"), null, r.getString("description"),
                        r.getInt("organization_id"), r.getInt("disaster_id")));
                }
            }
        }
        return needs;
    }
    public int insert(Need n) throws SQLException {
        String sql = "INSERT INTO need (title,unit,category,quantity,location,description,organization_id,disaster_id) SELECT ?,?,?,?,?,?,?,? FROM organization_disaster WHERE organization_id=? AND disaster_id=?";
        try (Connection c = DB.getConnection()) {
            c.setAutoCommit(false);
            try (PreparedStatement s = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                s.setString(1,n.getTitle()); s.setString(2,n.getUnit()); s.setString(3,n.getCategory().getDisplayName());
                s.setDouble(4,n.getRequiredQuantity()); s.setString(5,n.getDeliveryLocation()); s.setString(6,n.getDescription());
                s.setInt(7,n.getOrgId()); s.setInt(8,n.getDisasterId()); s.setInt(9,n.getOrgId()); s.setInt(10,n.getDisasterId());
                if (s.executeUpdate()!=1) throw new SQLException("Organization is not participating in this disaster");
                int id;
                try (ResultSet r=s.getGeneratedKeys()) { if (!r.next()) throw new SQLException("Missing generated key"); id=r.getInt(1); }
                try (PreparedStatement t=c.prepareStatement("INSERT INTO timeslot (need_id,datetime) VALUES (?,?)")) {
                    for (TimeSlot slot:n.getAvailableSlots()) { t.setInt(1,id); t.setTimestamp(2,Timestamp.valueOf(slot.getDateTime())); t.addBatch(); }
                    t.executeBatch();
                }
                c.commit(); return id;
            } catch (SQLException | RuntimeException e) { c.rollback(); throw e; }
        }
    }
}
