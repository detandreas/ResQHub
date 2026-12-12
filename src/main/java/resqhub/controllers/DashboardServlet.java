package resqhub.controllers;

import java.io.IOException;
import java.sql.SQLException;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import resqhub.dao.NeedDAO;
import resqhub.dao.OrganizationDAO;
import resqhub.dao.PledgeDAO;
import resqhub.models.User;

/** "My organization" page: the needs and pledge numbers of the representative's organization. */
public class DashboardServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = Auth.requireRepresentative(request, response);
        if (user == null) {
            return;
        }

        int organizationId = user.getOrganizationId();
        try {
            request.setAttribute("organization", new OrganizationDAO().findById(organizationId));
            request.setAttribute("needs", new NeedDAO().findByOrganization(organizationId));
            request.setAttribute("pendingCount", new PledgeDAO().count(organizationId, "pending"));
            request.setAttribute("receivedCount", new PledgeDAO().count(organizationId, "received"));
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        request.getRequestDispatcher("/resqhub/dashboard.jsp").forward(request, response);
    }
}
