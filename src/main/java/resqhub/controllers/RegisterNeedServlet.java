package resqhub.controllers;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import resqhub.dao.DisasterDAO;
import resqhub.dao.NeedDAO;
import resqhub.dao.OrganizationDAO;
import resqhub.models.Category;
import resqhub.models.Need;
import resqhub.models.TimeSlot;
import resqhub.models.User;

/** Shows the "Publish a need" form and saves the need. */
public class RegisterNeedServlet extends HttpServlet {

    private static final int MAX_QUANTITY = 100000;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = Auth.requireRepresentative(request, response);
        if (user == null) {
            return;
        }

        // Left here by doPost before its redirect; removed so that it is shown only once
        HttpSession session = request.getSession();
        request.setAttribute("publishedNeed", session.getAttribute("publishedNeed"));
        session.removeAttribute("publishedNeed");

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

        try {
            Need need = readNeed(request, user.getOrganizationId());
            new NeedDAO().insert(need);

            // Redirect after saving, so that refreshing the page can't publish the need again
            request.getSession().setAttribute("publishedNeed", "“" + need.getTitle() + "” ("
                + Html.number(need.getRequiredQuantity()) + " " + need.getUnit() + ") is now live.");
            response.sendRedirect(request.getContextPath() + "/resqhub/publish");

        } catch (IllegalArgumentException | DateTimeParseException e) {
            request.setAttribute("error", "Complete all required fields and choose delivery times in the future.");
            showForm(request, response, user);

        } catch (SQLException e) {
            getServletContext().log("Publishing a need failed", e);
            request.setAttribute("error", "The need could not be saved.");
            showForm(request, response, user);
        }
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
        int disasterId = Integer.parseInt(required(request, "eventId", 10));
        Category category = Category.valueOf(required(request, "category", 20).toUpperCase());
        String title = required(request, "title", 80);
        int quantity = Integer.parseInt(required(request, "quantity", 10));
        String unit = required(request, "unit", 30);
        String deliveryAddress = required(request, "deliveryAddress", 250);
        List<TimeSlot> slots = readSlots(request.getParameter("slots"));
        String notes = text(request, "notes", 300);

        if (quantity < 1 || quantity > MAX_QUANTITY) {
            throw new IllegalArgumentException("Invalid quantity");
        }
        return new Need(title, unit, category, quantity, deliveryAddress, slots, notes, organizationId, disasterId);
    }

    /** Reads the times chosen in the calendar, e.g. "2026-12-20T10:00,2026-12-21T14:00". */
    private List<TimeSlot> readSlots(String value) {
        if (value == null) {
            throw new IllegalArgumentException("Missing delivery times");
        }
        List<TimeSlot> slots = new ArrayList<>();
        for (String time : value.split(",", -1)) { // -1 keeps empty parts, so they are rejected below
            LocalDateTime dateTime = LocalDateTime.parse(time);
            if (dateTime.isBefore(LocalDateTime.now())) {
                throw new IllegalArgumentException("Delivery time in the past");
            }
            slots.add(new TimeSlot(dateTime, null));
        }
        return slots;
    }

    private String required(HttpServletRequest request, String name, int maxLength) {
        String value = text(request, name, maxLength);
        if (value.isEmpty()) {
            throw new IllegalArgumentException("Missing " + name);
        }
        return value;
    }

    private String text(HttpServletRequest request, String name, int maxLength) {
        String value = request.getParameter(name);
        if (value == null) {
            return "";
        }
        // Browsers send a new line as two characters but count it as one for maxlength
        value = value.replace("\r\n", "\n").trim();
        if (value.length() > maxLength) {
            throw new IllegalArgumentException("Too long: " + name);
        }
        return value;
    }
}
