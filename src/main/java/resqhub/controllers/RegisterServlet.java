// TODO: 
package resqhub.controllers;

import java.io.IOException;
import java.sql.SQLException;
import java.util.regex.Pattern;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import resqhub.models.Organization;
import resqhub.models.User;
import resqhub.dao.UserDAO;
import resqhub.dao.OrganizationDAO;

public class RegisterServlet extends HttpServlet {

    // local part: letters, digits and . _ % + -
    // domain: letters, digits, dots and hyphens, ending in a TLD of 2+ letters
    private static final Pattern EMAIL_PATTERN =
        Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    @Override
    public void doGet(HttpServletRequest request, HttpServletResponse response)
        throws ServletException, IOException {
        request.getRequestDispatcher("/resqhub/register.jsp").forward(request, response);
    }

    @Override
    public void doPost(HttpServletRequest request, HttpServletResponse response)
        throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        // The parameter names that register.jsp sends
        String firstname = request.getParameter("firstName");
        String lastname = request.getParameter("lastName");
        String email = request.getParameter("email");
        String phone = request.getParameter("phone");
        String password = request.getParameter("password");
        String role = request.getParameter("role");

        if (isBlank(firstname) || isBlank(lastname) || isBlank(phone)) {
            showError(request, response, "Please fill in all the fields.");
            return;
        }

        if (!validateEmail(email)) {
            showError(request, response, "Please enter a valid email address.");
            return;
        }

        // The email is also the username, and the username column holds at most 50 characters
        if (email.length() > 50) {
            showError(request, response, "The email must be at most 50 characters.");
            return;
        }

        if (!validatePassword(password)) {
            showError(request, response, "The password must be at least 6 characters.");
            return;
        }

        // The form sends "citizen" or "hub"; the user table stores "contributor" or "organization representative"
        String dbRole = "contributor";
        Integer orgId = null;

        if ("hub".equals(role)) {
            dbRole = "organization representative";

            Organization org;
            try {
                org = new OrganizationDAO().findByName(request.getParameter("organizationName"));
            } catch (SQLException e) {
                throw new ServletException(e);
            }

            if (org == null) {
                showError(request, response, "There is no organization with this name.");
                return;
            }
            orgId = org.getId();
        }

        User user = new User(firstname, lastname, email, password, email, phone, null, dbRole, orgId);

        UserDAO userDAO = new UserDAO();
        try {
            userDAO.register(user);
            // Load the new user again, to get the id the database gave it
            user = userDAO.findUserByEmail(email);
        } catch (IllegalArgumentException e) {
            showError(request, response, "An account with this email already exists.");
            return;
        } catch (SQLException e) {
            throw new ServletException(e);
        }

        // Sign the new user in, the same way LoginServlet does
        request.getSession().invalidate();
        request.getSession().setAttribute("authenticated_user", user);

        Integer offerNeed = OfferServlet.positiveId(request.getParameter("offerNeed"));
        String page = user.isOrganizationRepresentative() ? "dashboard"
            : offerNeed != null && "contributor".equals(user.getRole()) ? "offer?need=" + offerNeed : "home";
        response.sendRedirect(response.encodeRedirectURL(request.getContextPath() + "/resqhub/" + page));
    }

    /** Shows the form again with an error; the fields keep what the user typed. */
    private void showError(HttpServletRequest request, HttpServletResponse response, String message)
        throws ServletException, IOException {
        request.setAttribute("error", message);
        doGet(request, response);
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    public boolean validateEmail(String email) {
        return email != null && EMAIL_PATTERN.matcher(email).matches();
    }

    public boolean validatePassword(String pw) {
        return pw != null && pw.trim().length() >= 6;
    }
}
