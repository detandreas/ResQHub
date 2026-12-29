package resqhub.controllers;

import java.io.IOException;
import java.sql.SQLException;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import resqhub.dao.UserDAO;
import resqhub.models.User;

/** Shows the sign-in form and signs users in. */
public class LoginServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("/resqhub/login.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        User user;
        try {
            user = new UserDAO().authenticate(request.getParameter("email"), request.getParameter("password"));
        } catch (SQLException e) {
            throw new ServletException(e);
        }

        if (user == null) {
            request.setAttribute("error", "Invalid email or password.");
            doGet(request, response);
            return;
        }

        // Start a new session, so that a session id from before the sign-in can't be reused
        request.getSession().invalidate();
        request.getSession().setAttribute("authenticated_user", user);

        Integer offerNeed = OfferServlet.positiveId(request.getParameter("offerNeed"));
        String page = user.isOrganizationRepresentative() ? "dashboard"
            : offerNeed != null && "contributor".equals(user.getRole()) ? "offer?need=" + offerNeed : "home";
        response.sendRedirect(response.encodeRedirectURL(request.getContextPath() + "/resqhub/" + page));
    }
}
