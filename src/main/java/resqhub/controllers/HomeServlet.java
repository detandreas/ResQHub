package resqhub.controllers;
import resqhub.dao.*;
import javax.servlet.*;
import javax.servlet.http.*;
import java.io.IOException;
import java.sql.*;
import java.util.*;
public class HomeServlet extends HttpServlet {
    protected void doGet(HttpServletRequest req,HttpServletResponse res) throws ServletException,IOException {
        try {
            req.setAttribute("needs",new NeedDAO().getAllNeeds());
            req.setAttribute("organizations",new OrganizationDAO().findAll());
            Map<Integer,String> events=new LinkedHashMap<>(),types=new HashMap<>(),kinds=new HashMap<>();
            try(Connection c=DB.getConnection(); PreparedStatement s=c.prepareStatement("SELECT id,title,type FROM disaster ORDER BY title"); ResultSet rs=s.executeQuery()){
                while(rs.next()){
                    int id=rs.getInt("id");String type=rs.getString("type");String t=type==null?"":type.toLowerCase(Locale.ROOT);
                    events.put(id,rs.getString("title"));types.put(id,type);
                    kinds.put(id,t.equals("wildfire")?"fire":t.equals("earthquake")?"quake":t.equals("landslide")?"landslide":t.startsWith("industrial")?"industrial":"flood");
                }
            }
            req.setAttribute("events",events);req.setAttribute("types",types);req.setAttribute("kinds",kinds);
            req.getRequestDispatcher("/WEB-INF/views/home.jsp").forward(req,res);
        } catch(SQLException e){throw new ServletException(e);}
    }
}
