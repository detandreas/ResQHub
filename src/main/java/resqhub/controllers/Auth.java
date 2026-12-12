package resqhub.controllers;

import java.io.IOException;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import resqhub.models.User;

/** Access check for the pages that only organization representatives can open. */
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
}
