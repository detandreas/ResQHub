package resqhub.controllers;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import resqhub.dao.DisasterDAO;
import resqhub.dao.NeedDAO;
import resqhub.dao.OrganizationDAO;
import resqhub.models.Category;
import resqhub.models.Disaster;
import resqhub.models.Need;
import resqhub.models.TimeSlot;
import resqhub.models.User;

/**
 * Shows the "Publish a need" form and saves the need.
 * With ?id=... the same form edits a need of the user's organization.
 */
public class RegisterNeedServlet extends HttpServlet {

    private static final int MAX_QUANTITY = 100000;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = Auth.requireRepresentative(request, response);
        if (user == null) {
            return;
        }

        Need existing = findExistingNeed(request, user);
        if (request.getParameter("id") != null && existing == null) {
            showNotFound(request, response, user);
            return;
        }

        // Left here by doPost before its redirect; removed so that it is shown only once
        HttpSession session = request.getSession();
        request.setAttribute("savedMessage", session.getAttribute("savedMessage"));
        session.removeAttribute("savedMessage");

        request.setAttribute("existingNeed", existing);
        showForm(request, response, user);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        User user = Auth.requireRepresentative(request, response);
        if (user == null) {
            return;
        }

        Need existing = findExistingNeed(request, user);
        if (request.getParameter("id") != null && existing == null) {
            showNotFound(request, response, user);
            return;
        }
        request.setAttribute("existingNeed", existing);

        try {
            Need need = readNeed(request, user.getOrganizationId());
            checkDisaster(need, user.getOrganizationId());

            String message;
            String formUrl = request.getContextPath() + "/resqhub/publish";
            if (existing == null) {
                new NeedDAO().insert(need);
                message = "“" + need.getTitle() + "” (" + Html.number(need.getRequiredQuantity())
                    + " " + need.getUnit() + ") is now live.";
            } else {
                checkEditAllowed(existing, need);
                need.setId(existing.getId());
                new NeedDAO().update(need);
                message = "“" + need.getTitle() + "” has been updated.";
                formUrl += "?id=" + need.getId();
            }

            // Redirect after saving, so that refreshing the page can't save the need again
            request.getSession().setAttribute("savedMessage", message);
            response.sendRedirect(formUrl);

        } catch (IllegalArgumentException e) {
            request.setAttribute("error", e.getMessage());
            showForm(request, response, user);

        } catch (SQLException e) {
            getServletContext().log("Saving a need failed", e);
            request.setAttribute("error", "The need could not be saved.");
            showForm(request, response, user);
        }
    }

    /** The need named by ?id=..., or null if there is no id or the need belongs to another organization. */
    private Need findExistingNeed(HttpServletRequest request, User user) throws ServletException {
        String id = request.getParameter("id");
        if (id == null) {
            return null;
        }
        try {
            return new NeedDAO().findOwned(Integer.parseInt(id), user.getOrganizationId());
        } catch (NumberFormatException e) {
            return null;
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    /** The disaster must be one that the user's organization responds to. */
    private void checkDisaster(Need need, int organizationId) throws SQLException {
        for (Disaster disaster : new DisasterDAO().findByOrganization(organizationId)) {
            if (disaster.getId().equals(need.getDisasterId())) {
                return;
            }
        }
        throw new IllegalArgumentException("Select a valid disaster event for your organization.");
    }

    /** Contributors have already pledged against the need, so some fields can't change any more. */
    private void checkEditAllowed(Need existing, Need edited) {
        double pending = existing.getPendingQuantity();
        double committed = existing.getReceivedQuantity() + pending;

        if (edited.getRequiredQuantity() < committed) {
            throw new IllegalArgumentException("Required quantity cannot go below "
                + Html.number(committed) + ", the amount already received or pledged.");
        }

        boolean sameKind = existing.getUnit().equals(edited.getUnit())
            && existing.getCategory() == edited.getCategory()
            && existing.getDisasterId().equals(edited.getDisasterId());
        if (committed > 0 && !sameKind) {
            throw new IllegalArgumentException(
                "Disaster event, category and unit cannot change while aid is received or pledged.");
        }

        if (pending > 0 && !existing.getDeliveryLocation().equals(edited.getDeliveryLocation())) {
            throw new IllegalArgumentException(
                "Delivery / meeting point cannot change while offers are pending.");
        }
    }

    private void showNotFound(HttpServletRequest request, HttpServletResponse response, User user)
            throws ServletException, IOException {
        request.setAttribute("notFound", true);
        response.setStatus(HttpServletResponse.SC_NOT_FOUND);
        showForm(request, response, user);
    }

    private void showForm(HttpServletRequest request, HttpServletResponse response, User user)
            throws ServletException, IOException {
        int organizationId = user.getOrganizationId();
        try {
            request.setAttribute("organization", new OrganizationDAO().findById(organizationId));
            request.setAttribute("disasters", new DisasterDAO().findByOrganization(organizationId));
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        request.getRequestDispatcher("/resqhub/need-form.jsp").forward(request, response);
    }

    /** Creates a Need from the form fields. Throws an exception if a field is missing or invalid. */
    private Need readNeed(HttpServletRequest request, int organizationId) {
        int disasterId;
        try {
            disasterId = Integer.parseInt(required(request, "eventId", "disaster event", 10));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Select a valid disaster event.");
        }

        Category category;
        try {
            category = Category.valueOf(required(request, "category", "category", 20).toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Select a valid category (Goods or Volunteers).");
        }

        String title = required(request, "title", "need title", 80);

        int quantity;
        try {
            quantity = Integer.parseInt(required(request, "quantity", "required quantity", 10));
        } catch (NumberFormatException e) {
            quantity = 0;
        }
        if (quantity < 1 || quantity > MAX_QUANTITY) {
            throw new IllegalArgumentException("Required quantity must be a whole number between 1 and " + MAX_QUANTITY + ".");
        }

        String unit = required(request, "unit", "unit", 30);
        String deliveryAddress = required(request, "deliveryAddress", "delivery / meeting point", 250);
        List<TimeSlot> slots = readSlots(request.getParameter("slots"));
        String notes = text(request, "notes", "notes", 300);
        return new Need(title, unit, category, quantity, deliveryAddress, slots, notes, organizationId, disasterId);
    }

    /** Reads the times chosen in the calendar, e.g. "2026-12-20T10:00,2026-12-21T14:00". */
    private List<TimeSlot> readSlots(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("Select at least one delivery time.");
        }
        List<TimeSlot> slots = new ArrayList<>();
        for (String time : value.split(",", -1)) { // -1 keeps empty parts, so they are rejected below
            LocalDateTime dateTime;
            try {
                dateTime = LocalDateTime.parse(time);
            } catch (DateTimeParseException e) {
                throw new IllegalArgumentException("Select valid delivery dates and times.");
            }
            if (!dateTime.isAfter(LocalDateTime.now())) {
                throw new IllegalArgumentException("Delivery times must be in the future.");
            }
            slots.add(new TimeSlot(dateTime, null));
        }
        return slots;
    }

    private String required(HttpServletRequest request, String name, String label, int maxLength) {
        String value = text(request, name, label, maxLength);
        if (value.isEmpty()) {
            throw new IllegalArgumentException("Complete the " + label + " field.");
        }
        return value;
    }

    private String text(HttpServletRequest request, String name, String label, int maxLength) {
        String value = request.getParameter(name);
        if (value == null) {
            return "";
        }
        // Browsers send a new line as two characters but count it as one for maxlength
        value = value.replace("\r\n", "\n").trim();
        if (value.length() > maxLength) {
            throw new IllegalArgumentException("The " + label + " field must be at most " + maxLength + " characters.");
        }
        return value;
    }
}
