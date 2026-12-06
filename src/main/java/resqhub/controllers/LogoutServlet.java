package resqhub.controllers;
import javax.servlet.http.*;
import java.io.IOException;
public class LogoutServlet extends HttpServlet {
    protected void doPost(HttpServletRequest req,HttpServletResponse res)throws IOException{
        HttpSession s=req.getSession(false);if(s!=null)s.invalidate();
        res.sendRedirect(req.getContextPath()+"/resqhub/home");
    }
}
