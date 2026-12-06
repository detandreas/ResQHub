package resqhub.dao;
import resqhub.models.User;
import java.sql.*;
public class UserDAO {
    public User authenticate(String email,String password)throws SQLException{
        if(email==null||password==null||email.trim().isEmpty()||password.isEmpty())return null;
        try(Connection c=DB.getConnection();PreparedStatement s=c.prepareStatement("SELECT * FROM user WHERE email=?")){
            s.setString(1,email.trim());
            try(ResultSet r=s.executeQuery()){
                if(!r.next()||!password.equals(r.getString("password")))return null;
                int org=r.getInt("organization_id");Integer orgId=r.wasNull()?null:org;
                return new User(r.getInt("id"),r.getString("firstname"),r.getString("lastname"),r.getString("username"),r.getString("email"),r.getString("phone"),r.getString("address"),r.getString("role"),orgId);
            }
        }
    }
}
