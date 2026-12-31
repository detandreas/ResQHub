package resqhub.controllers;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.UUID;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import resqhub.dao.NeedDAO;
import resqhub.dao.PledgeDAO;
import resqhub.models.Need;
import resqhub.models.Pledge;
import resqhub.models.Receipt;
import resqhub.models.User;

/** Shows the offer form and records a contributor's pledge. */
public class OfferServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Integer id = Form.positiveInt(request.getParameter("need"));
        if (id == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        User user = Auth.requireContributor(request, response, id);
        if (user == null) return;

        HttpSession session = request.getSession();
        Receipt receipt = (Receipt) session.getAttribute("offerReceipt");
        if (receipt != null && receipt.getPledge().getNeedId().equals(id)
                && receipt.getPledge().getId().equals(Form.positiveInt(request.getParameter("saved")))) {
            request.setAttribute("receipt", receipt);
            request.getRequestDispatcher("/resqhub/offerHelpForm.jsp").forward(request, response);
            return;
        }

        showForm(request, response, id, user);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        Integer needId = Form.positiveInt(request.getParameter("need"));
        if (needId == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        User user = Auth.requireContributor(request, response, needId);
        if (user == null) return;

        HttpSession session = request.getSession();
        String token = (String) session.getAttribute("offerToken");
        if (token == null || !token.equals(request.getParameter("token"))) {
            request.setAttribute("error", "The form has expired. Please try again.");
            showForm(request, response, needId, user);
            return;
        }

        try {
            Need need = new NeedDAO().findById(needId);
            if (need == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }

            Pledge pledge = readPledge(request, needId, user);
            LocalDateTime deliveryTime = new PledgeDAO().insert(pledge);

            session.setAttribute("offerReceipt", new Receipt(pledge, need, deliveryTime));
            response.sendRedirect(response.encodeRedirectURL(request.getContextPath()
                + "/resqhub/offer?need=" + needId + "&saved=" + pledge.getId()));
        } catch (IllegalArgumentException e) {
            request.setAttribute("error", e.getMessage());
            showForm(request, response, needId, user);
        } catch (SQLException e) {
            log("Unable to record pledge", e);
            request.setAttribute("error", "Your offer could not be saved. Please try again.");
            showForm(request, response, needId, user);
        }
    }

    private void showForm(HttpServletRequest request, HttpServletResponse response, int id, User user)
            throws ServletException, IOException {
        try {
            Need need = new NeedDAO().findById(id);
            if (need == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            request.setAttribute("need", need);
            request.setAttribute("slots", need.getUpcomingSlots());
            request.setAttribute("contributor", user);
            HttpSession session = request.getSession();
            if (session.getAttribute("offerToken") == null) {
                session.setAttribute("offerToken", UUID.randomUUID().toString());
            }
            request.getRequestDispatcher("/resqhub/offerHelpForm.jsp").forward(request, response);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    /** Creates a Pledge from the form fields. Throws an exception if a field is missing or invalid. */
    private Pledge readPledge(HttpServletRequest request, int needId, User user) {
        Integer quantity = Form.positiveInt(request.getParameter("quantity"));
        if (quantity == null) {
            throw new IllegalArgumentException("Enter a positive whole quantity.");
        }
        Integer slotId = Form.positiveInt(request.getParameter("slot"));
        if (slotId == null) {
            throw new IllegalArgumentException("Choose a delivery time.");
        }
        String name = Form.required(request, "name", "full name", 200);
        String email = Form.required(request, "email", "email", 150);
        if (!Form.isEmail(email)) {
            throw new IllegalArgumentException("Enter a valid email address.");
        }
        String phone = Form.required(request, "phone", "phone", 20);

        return new Pledge(LocalDateTime.now(), quantity, name, email, phone,
            needId, user.getId(), slotId);
    }
}
