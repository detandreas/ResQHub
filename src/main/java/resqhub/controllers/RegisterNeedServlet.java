package resqhub.controllers;
import resqhub.dao.*;
import resqhub.models.*;
import javax.servlet.*;
import javax.servlet.http.*;
import java.io.IOException;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.*;

public class RegisterNeedServlet extends HttpServlet {
    private User representative(HttpServletRequest req) {
        HttpSession s=req.getSession(false);
        User u=s==null?null:(User)s.getAttribute("authenticated_user");
        return u!=null && "organization representative".equals(u.getRole()) && u.getOrganizationId()!=null?u:null;
    }
    protected void doGet(HttpServletRequest req,HttpServletResponse res) throws ServletException,IOException {
        User u=representative(req); if(u==null){res.sendError(403);return;}
        Object published=req.getSession().getAttribute("publishedNeed");
        req.getSession().removeAttribute("publishedNeed");
        req.setAttribute("publishedNeed",published);
        show(req,res,u);
    }
    private void show(HttpServletRequest req,HttpServletResponse res,User u) throws ServletException,IOException {
        Map<Integer,String> events=new LinkedHashMap<>();
        try(Connection c=DB.getConnection();PreparedStatement s=c.prepareStatement("SELECT d.id,d.title FROM disaster d JOIN organization_disaster od ON d.id=od.disaster_id WHERE od.organization_id=? ORDER BY d.title")){
            s.setInt(1,u.getOrganizationId());
            try(ResultSet r=s.executeQuery()){while(r.next())events.put(r.getInt(1),r.getString(2));}
        }catch(SQLException e){throw new ServletException(e);}
        try { req.setAttribute("organization",new OrganizationDAO().findById(u.getOrganizationId())); } catch(SQLException e){throw new ServletException(e);}
        req.setAttribute("events",events);
        req.getRequestDispatcher("/WEB-INF/views/needForm.jsp").forward(req,res);
    }
    protected void doPost(HttpServletRequest req,HttpServletResponse res) throws ServletException,IOException {
        req.setCharacterEncoding("UTF-8");
        User u=representative(req);if(u==null){res.sendError(403);return;}
        try {
            String title=required(req,"title",80),unit="VOLUNTEERS".equals(req.getParameter("category"))?"people":required(req,"unit",30),location=required(req,"location",250);
            double quantity=Double.parseDouble(req.getParameter("quantity"));
            if(!Double.isFinite(quantity)||quantity<1||quantity>100000||quantity!=Math.floor(quantity))throw new IllegalArgumentException();
            if(req.getParameter("description")!=null && req.getParameter("description").length()>300)throw new IllegalArgumentException();
            int event=Integer.parseInt(req.getParameter("disaster"));
            Category category=Category.valueOf(req.getParameter("category"));
            List<TimeSlot> slots=new ArrayList<>();
            Set<LocalDateTime> seen=new HashSet<>();
            String[] values=req.getParameterValues("slot");
            if(values!=null)for(String v:values)if(!v.trim().isEmpty()){
                LocalDateTime dt=LocalDateTime.parse(v);
                if(!dt.isAfter(LocalDateTime.now())||!seen.add(dt))throw new IllegalArgumentException();
                slots.add(new TimeSlot(dt,null));
            }
            if(slots.isEmpty())throw new IllegalArgumentException();
            String eventTitle;
            try(Connection c=DB.getConnection(); PreparedStatement s=c.prepareStatement("SELECT title FROM disaster WHERE id=?")){
                s.setInt(1,event);
                try(ResultSet r=s.executeQuery()){if(!r.next())throw new IllegalArgumentException();eventTitle=r.getString(1);}
            }
            new NeedDAO().insert(new Need(title,unit,category,quantity,location,slots,req.getParameter("description"),u.getOrganizationId(),event));
            req.getSession().setAttribute("publishedNeed","“"+title+"” ("+java.math.BigDecimal.valueOf(quantity).stripTrailingZeros().toPlainString()+" "+unit+") is now live for "+eventTitle+".");
            res.sendRedirect(req.getContextPath()+"/resqhub/publish");
        }catch(IllegalArgumentException | java.time.DateTimeException e){
            req.setAttribute("error","Please enter valid need details and future delivery times.");show(req,res,u);
        }catch(SQLException e){
            getServletContext().log("Publish need failed",e);
            req.setAttribute("error","The need could not be saved.");show(req,res,u);
        }
    }
    private String required(HttpServletRequest r,String key,int max){
        String v=r.getParameter(key);
        if(v==null||v.trim().isEmpty()||v.trim().length()>max)throw new IllegalArgumentException();
        return v.trim();
    }
}
