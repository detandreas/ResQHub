package resqhub.controllers;
import resqhub.dao.UserDAO;
import resqhub.models.User;
import javax.servlet.*;
import javax.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
public class LoginServlet extends HttpServlet {
    protected void doGet(HttpServletRequest req,HttpServletResponse res)throws ServletException,IOException{
        req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req,res);
    }
    protected void doPost(HttpServletRequest req,HttpServletResponse res)throws ServletException,IOException{
        req.setCharacterEncoding("UTF-8");
        try {
            User u=new UserDAO().authenticate(req.getParameter("email"),req.getParameter("password"));
            if(u==null){req.setAttribute("error","Invalid email or password.");doGet(req,res);return;}
            HttpSession old=req.getSession(false);if(old!=null)old.invalidate();
            req.getSession(true).setAttribute("authenticated_user",u);
            res.sendRedirect(req.getContextPath()+"/resqhub/"+("organization representative".equals(u.getRole())?"dashboard":"home"));
        }catch(SQLException e){throw new ServletException(e);}
    }
}
