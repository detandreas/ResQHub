package resqhub.controllers;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.regex.Pattern;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import resqhub.dao.NeedDAO;
import resqhub.dao.PledgeDAO;
import resqhub.models.Need;
import resqhub.models.Pledge;
import resqhub.models.TimeSlot;
import resqhub.models.User;

/** Shows the offer form and records a contributor's pledge. */
public class OfferServlet extends HttpServlet {

    private static final Pattern EMAIL = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    /** Only positive numeric need ids are accepted, including after login or registration. */
    public static Integer positiveId(String value) {
        try {
            int id = Integer.parseInt(value);
            return id > 0 ? id : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Integer id = positiveId(request.getParameter("need"));
        if (id == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        User user = requireContributor(request, response, id);
        if (user == null) return;

        HttpSession session = request.getSession();
        Receipt receipt = (Receipt) session.getAttribute("offerReceipt");
        if (receipt != null && receipt.pledge.getNeedId().equals(id)
                && receipt.pledge.getId().equals(positiveId(request.getParameter("saved")))) {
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
        Integer needId = positiveId(request.getParameter("need"));
        if (needId == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        User user = requireContributor(request, response, needId);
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

            Integer quantity = positiveId(request.getParameter("quantity"));
            if (quantity == null) {
                throw new IllegalArgumentException("Enter a positive whole quantity.");
            }
            Integer slotId = positiveId(request.getParameter("slot"));
            if (slotId == null) {
                throw new IllegalArgumentException("Choose a delivery time.");
            }
            String name = required(request, "name", "full name", 200);
            String email = required(request, "email", "email", 150);
            if (!EMAIL.matcher(email).matches()) {
                throw new IllegalArgumentException("Enter a valid email address.");
            }
            String phone = required(request, "phone", "phone", 20);

            Pledge pledge = new Pledge(LocalDateTime.now(), quantity, name, email, phone,
                needId, user.getId(), slotId);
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

    private User requireContributor(HttpServletRequest request, HttpServletResponse response, int needId)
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

    private void showForm(HttpServletRequest request, HttpServletResponse response, int id, User user)
            throws ServletException, IOException {
        try {
            Need need = new NeedDAO().findById(id);
            if (need == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            List<TimeSlot> slots = new ArrayList<>();
            for (TimeSlot slot : need.getAvailableSlots()) {
                if (slot.getDateTime().isAfter(LocalDateTime.now())) {
                    slots.add(slot);
                }
            }
            request.setAttribute("need", need);
            request.setAttribute("slots", slots);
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

    private String required(HttpServletRequest request, String field, String label, int limit) {
        String value = request.getParameter(field);
        if (value == null || value.trim().isEmpty() || value.trim().length() > limit) {
            throw new IllegalArgumentException("Enter a valid " + label + " (max. " + limit + " characters).");
        }
        return value.trim();
    }

    /** Snapshot of the submitted offer for the confirmation after redirect. */
    public static class Receipt {
        public final Pledge pledge;
        public final Need need;
        public final LocalDateTime deliveryTime;

        Receipt(Pledge pledge, Need need, LocalDateTime deliveryTime) {
            this.pledge = pledge;
            this.need = need;
            this.deliveryTime = deliveryTime;
        }
    }
}
