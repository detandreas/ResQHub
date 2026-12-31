package resqhub.controllers;

import java.io.IOException;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import resqhub.models.User;

/** Access checks for pages that need a certain role, and where users go after signing in. */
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

    /**
     * Returns the signed-in contributor who offers help for the given need.
     * Guests go to the registration page, which brings them back to the need; other users get a 403.
     * In both cases it returns null, so the servlet must stop there.
     */
    public static User requireContributor(HttpServletRequest request, HttpServletResponse response, int needId)
            throws IOException {
        User user = (User) request.getSession().getAttribute("authenticated_user");

        if (user == null) {
            response.sendRedirect(response.encodeRedirectURL(request.getContextPath()
                + "/resqhub/register?offerNeed=" + needId));
            return null;
        }
        if (!"contributor".equals(user.getRole()) || user.getId() == null) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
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
        Integer offerNeed = Form.positiveInt(request.getParameter("offerNeed"));
        if (offerNeed != null && "contributor".equals(user.getRole())) {
            return "offer?need=" + offerNeed;
        }

        return "home";
    }
}
