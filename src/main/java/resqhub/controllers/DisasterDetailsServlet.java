package resqhub.controllers;

import java.io.IOException;
import java.sql.SQLException;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import resqhub.models.Disaster;
import resqhub.dao.DisasterDAO;
import resqhub.dao.OrganizationDAO;
import resqhub.dao.NeedDAO;

/** Disaster details page: Disaster info and its underlying needs by organization. Anyone can open it, also without signing in. */
public class DisasterDetailsServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int id;
        try {
            id = Integer.parseInt(request.getParameter("id"));
        } catch (NumberFormatException e) { // also thrown when the id is missing.
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        try {
            Disaster disaster = new DisasterDAO().findById(id);
            if (disaster == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            request.setAttribute("disaster", disaster);
            request.setAttribute("organizations", new OrganizationDAO().findByDisasterId(id));
            request.setAttribute("needs", new NeedDAO().findByDisasterId(id));
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        request.getRequestDispatcher("/resqhub/disasterDetails.jsp").forward(request, response);
    }
}
