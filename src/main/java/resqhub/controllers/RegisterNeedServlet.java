package resqhub.controllers;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.HashSet;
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
import resqhub.models.Disaster;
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

        if (!loadEdit(request, response, user)) return;

        // Left here by doPost before its redirect; removed so that it is shown only once
        HttpSession session = request.getSession();
        Need existing = (Need) request.getAttribute("existingNeed");
        if (existing == null) {
            request.setAttribute("publishedNeed", session.getAttribute("publishedNeed"));
            session.removeAttribute("publishedNeed");
        } else if (existing.getId().equals(session.getAttribute("updatedNeedId"))) {
            request.setAttribute("updatedNeed", session.getAttribute("updatedNeed"));
            session.removeAttribute("updatedNeed");
            session.removeAttribute("updatedNeedId");
        }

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

        if (!loadEdit(request, response, user)) return;
        try {
            Need need = readNeed(request, user.getOrganizationId());
            boolean allowedDisaster = false;
            for (Disaster disaster : new DisasterDAO().findByOrganization(user.getOrganizationId())) {
                if (disaster.getId().equals(need.getDisasterId())) {
                    allowedDisaster = true;
                    break;
                }
            }
            if (!allowedDisaster) {
                throw new IllegalArgumentException("Select a valid disaster event for your organization.");
            }
            Need existing = (Need) request.getAttribute("existingNeed");
            if (existing == null) {
                new NeedDAO().insert(need);
            } else {
                need.setId(existing.getId());
                new NeedDAO().update(need);
            }

            // Redirect after saving, so that refreshing the page can't publish the need again
            String amount = Html.number(need.getRequiredQuantity()) + " " + need.getUnit();
            if (existing == null) {
                request.getSession().setAttribute("publishedNeed", "“" + need.getTitle() + "” (" + amount + ") is now live.");
            } else {
                request.getSession().setAttribute("updatedNeedId", existing.getId());
                request.getSession().setAttribute("updatedNeed", describeChanges(existing, need));
            }
            response.sendRedirect(request.getContextPath() + "/resqhub/publish"
                + (existing == null ? "" : "?id=" + existing.getId()));

        } catch (IllegalArgumentException e) {
            request.setAttribute("error", e.getMessage());
            showForm(request, response, user);

        } catch (SQLException e) {
            getServletContext().log("Publishing a need failed", e);
            request.setAttribute("error", "The need could not be saved.");
            showForm(request, response, user);
        }
    }

    /** Summarizes only the fields changed by the representative. */
    private String describeChanges(Need previous, Need current) {
        List<String> changes = new ArrayList<>();
        if (!Objects.equals(previous.getTitle(), current.getTitle()))
            changes.add("Title: “" + previous.getTitle() + "” → “" + current.getTitle() + "”");
        if (Double.compare(previous.getRequiredQuantity(), current.getRequiredQuantity()) != 0)
            changes.add("Quantity: " + Html.number(previous.getRequiredQuantity()) + " → "
                + Html.number(current.getRequiredQuantity()));
        if (!Objects.equals(previous.getUnit(), current.getUnit()))
            changes.add("Unit: " + previous.getUnit() + " → " + current.getUnit());
        if (previous.getCategory() != current.getCategory())
            changes.add("Category: " + previous.getCategory().getDisplayName() + " → "
                + current.getCategory().getDisplayName());
        if (!Objects.equals(previous.getDisasterId(), current.getDisasterId()))
            changes.add("Disaster event updated");
        if (!Objects.equals(previous.getDeliveryLocation(), current.getDeliveryLocation()))
            changes.add("Delivery / meeting point updated");
        String oldNotes = previous.getDescription() == null ? "" : previous.getDescription();
        String newNotes = current.getDescription() == null ? "" : current.getDescription();
        if (!oldNotes.equals(newNotes))
            changes.add("Notes updated");

        LocalDateTime now = LocalDateTime.now();
        Set<LocalDateTime> oldTimes = new HashSet<>();
        Set<LocalDateTime> newTimes = new HashSet<>();
        for (TimeSlot slot : previous.getAvailableSlots())
            if (slot.getDateTime().isAfter(now)) oldTimes.add(slot.getDateTime());
        for (TimeSlot slot : current.getAvailableSlots())
            if (slot.getDateTime().isAfter(now)) newTimes.add(slot.getDateTime());
        if (!oldTimes.equals(newTimes))
            changes.add("Available delivery times updated");

        if (changes.isEmpty()) return "No changes were made to “" + current.getTitle() + "”.";
        return "“" + current.getTitle() + "” updated. " + String.join("; ", changes) + ".";
    }

    /** The same endpoint handles editing when an owned need ID is supplied. */
    private boolean loadEdit(HttpServletRequest request, HttpServletResponse response, User user)
            throws ServletException, IOException {
        String rawId = request.getParameter("id");
        if (rawId == null) return true;
        try {
            Need existing = new NeedDAO().findOwned(Integer.parseInt(rawId), user.getOrganizationId());
            if (existing != null) {
                request.setAttribute("existingNeed", existing);
                return true;
            }
        } catch (NumberFormatException e) {
            // Invalid ID is treated like a missing need.
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        request.setAttribute("notFound", true);
        response.setStatus(HttpServletResponse.SC_NOT_FOUND);
        showForm(request, response, user);
        return false;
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
            if (disasterId < 1) {
                throw new NumberFormatException();
            }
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
            throw new IllegalArgumentException("Required quantity must be a whole number between 1 and 100000.");
        }
        if (quantity < 1 || quantity > MAX_QUANTITY) {
            throw new IllegalArgumentException("Required quantity must be between 1 and 100000.");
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
        for (String time : value.split(",", -1)) {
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
