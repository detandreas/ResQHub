package resqhub.controllers;
import resqhub.dao.*;
import resqhub.models.User;
import javax.servlet.*;
import javax.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;

public class DashboardServlet extends HttpServlet {
    protected void doGet(HttpServletRequest req,HttpServletResponse res) throws ServletException,IOException {
        HttpSession session=req.getSession(false);
        User user=session==null?null:(User)session.getAttribute("authenticated_user");
        if(user==null){res.sendRedirect(req.getContextPath()+"/resqhub/login");return;}
        if(!"organization representative".equals(user.getRole())||user.getOrganizationId()==null){res.sendError(403);return;}
        try {
            req.setAttribute("organization",new OrganizationDAO().findById(user.getOrganizationId()));
            req.setAttribute("needs",new NeedDAO().getNeedsByOrganization(user.getOrganizationId()));
            req.getRequestDispatcher("/WEB-INF/views/organizationDashboard.jsp").forward(req,res);
        } catch(SQLException e){throw new ServletException(e);}
    }
}
