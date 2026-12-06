package resqhub.controllers;
import resqhub.dao.*;
import javax.servlet.*;
import javax.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
public class HomeServlet extends HttpServlet {
    protected void doGet(HttpServletRequest req,HttpServletResponse res) throws ServletException,IOException {
        try {
            req.setAttribute("needs",new NeedDAO().getAllNeeds());
            req.setAttribute("organizations",new OrganizationDAO().findAll());
            req.getRequestDispatcher("/WEB-INF/views/home.jsp").forward(req,res);
        } catch(SQLException e){throw new ServletException(e);}
    }
}
