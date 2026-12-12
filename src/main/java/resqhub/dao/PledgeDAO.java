package resqhub.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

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
}
