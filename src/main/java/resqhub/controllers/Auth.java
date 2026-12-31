package resqhub.controllers;

import java.io.IOException;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import resqhub.models.User;

/** Access check for representative-only pages, and where users go after signing in. */
public class Auth {

    /**
     * Returns the signed-in organization representative.
     * For anyone else it redirects and returns null, so the servlet must stop there.
     */
    public static User requireRepresentative(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        User user = (User) request.getSession().getAttribute("authenticated_user");

        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/resqhub/login");
            return null;
        }
        if (!user.isOrganizationRepresentative()) {
            response.sendRedirect(request.getContextPath() + "/resqhub/home");
            return null;
        }
        return user;
    }

    /** Returns the page to open after signing in or registering, relative to /resqhub/. */
    public static String landingPage(User user, HttpServletRequest request) {
        if (user.isOrganizationRepresentative()) {
            return "dashboard";
        }

        // Set when a guest had to sign in or register while offering help for a need
        Integer offerNeed = OfferServlet.positiveId(request.getParameter("offerNeed"));
        if (offerNeed != null && "contributor".equals(user.getRole())) {
            return "offer?need=" + offerNeed;
        }

        return "home";
    }
}
