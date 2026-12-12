package resqhub.controllers;

import java.io.IOException;
import java.sql.SQLException;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import resqhub.dao.DisasterDAO;
import resqhub.dao.NeedDAO;
import resqhub.dao.OrganizationDAO;

/** Home page: every published need. Anyone can open it, also without signing in. */
public class HomeServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            request.setAttribute("needs", new NeedDAO().findAll());
            request.setAttribute("disasters", new DisasterDAO().findAll());
            request.setAttribute("organizations", new OrganizationDAO().findAll());
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        request.getRequestDispatcher("/resqhub/index.jsp").forward(request, response);
    }
}
