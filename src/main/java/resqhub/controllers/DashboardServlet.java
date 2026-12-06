package resqhub.controllers;
import resqhub.dao.*;
import resqhub.models.User;
import javax.servlet.*;
import javax.servlet.http.*;
import java.io.IOException;
import java.sql.*;
import java.util.*;

public class DashboardServlet extends HttpServlet {
    protected void doGet(HttpServletRequest req,HttpServletResponse res) throws ServletException,IOException {
        HttpSession session=req.getSession(false);
        User user=session==null?null:(User)session.getAttribute("authenticated_user");
        if(user==null){res.sendRedirect(req.getContextPath()+"/resqhub/login");return;}
        if(!"organization representative".equals(user.getRole())||user.getOrganizationId()==null){res.sendError(403);return;}
        try {
            resqhub.models.Organization org=new OrganizationDAO().findById(user.getOrganizationId());
            if(org==null){res.sendError(403);return;}
            req.setAttribute("organization",org);
            Map<Integer,String> events=new HashMap<>();
            Map<Integer,Double> received=new HashMap<>(),pending=new HashMap<>();
            int pendingCount=0,receivedCount=0;
            try(Connection c=DB.getConnection();PreparedStatement st=c.prepareStatement("SELECT n.id,d.title,COALESCE(SUM(CASE WHEN LOWER(p.status)='received' THEN p.quantity ELSE 0 END),0),COALESCE(SUM(CASE WHEN LOWER(p.status)='pending' THEN p.quantity ELSE 0 END),0),COUNT(CASE WHEN LOWER(p.status)='pending' THEN 1 END),COUNT(CASE WHEN LOWER(p.status)='received' THEN 1 END) FROM need n JOIN disaster d ON d.id=n.disaster_id LEFT JOIN pledge p ON p.need_id=n.id WHERE n.organization_id=? GROUP BY n.id,d.title")){
                st.setInt(1,user.getOrganizationId());
                try(ResultSet r=st.executeQuery()){while(r.next()){int id=r.getInt(1);events.put(id,r.getString(2));received.put(id,r.getDouble(3));pending.put(id,r.getDouble(4));pendingCount+=r.getInt(5);receivedCount+=r.getInt(6);}}
            }
            req.setAttribute("events",events);req.setAttribute("received",received);req.setAttribute("pending",pending);
            req.setAttribute("pendingCount",pendingCount);req.setAttribute("receivedCount",receivedCount);
            req.setAttribute("needs",new NeedDAO().getNeedsByOrganization(user.getOrganizationId()));
            req.getRequestDispatcher("/WEB-INF/views/organizationDashboard.jsp").forward(req,res);
        } catch(SQLException e){throw new ServletException(e);}
    }
}
