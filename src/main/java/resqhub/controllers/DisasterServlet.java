package resqhub.controllers;

import java.io.IOException;
import java.sql.SQLException;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import resqhub.dao.DisasterDAO;

/** Disaster page: every registered disaster. Anyone can open it, also without signing in. */
public class DisasterServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            request.setAttribute("disasters", new DisasterDAO().findAllWithCounts());
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        request.getRequestDispatcher("/resqhub/disasters.jsp").forward(request, response);
    }
}
