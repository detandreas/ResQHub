<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="resqhub.controllers.Html" %>
<%@ page import="resqhub.models.Disaster" %>
<%@ page import="resqhub.models.Organization" %>
<%@ page import="resqhub.models.Need" %>
<%@ page import="resqhub.models.TimeSlot" %>
<%@ page import="java.time.LocalDateTime" %>
<%
// The data comes from RegisterNeedServlet, so opening need-form.jsp directly goes there first
if (request.getAttribute("disasters") == null) {
    response.sendRedirect("publish");
    return;
}
List<Disaster> disasters = (List<Disaster>) request.getAttribute("disasters");
Organization organization = (Organization) request.getAttribute("organization");
boolean published = request.getAttribute("publishedNeed") != null;
boolean updated = request.getAttribute("updatedNeed") != null;
boolean saved = published || updated;
boolean notFound = Boolean.TRUE.equals(request.getAttribute("notFound"));
Need existing = (Need) request.getAttribute("existingNeed");
boolean editing = existing != null;
boolean submitted = "POST".equals(request.getMethod());
double committed = editing ? existing.getReceivedQuantity() + existing.getPendingQuantity() : 0;
String eventId = submitted ? request.getParameter("eventId") : editing ? existing.getDisasterId().toString() : "";
String category = submitted ? request.getParameter("category") : editing ? existing.getCategory().getDisplayName() : "Goods";
String title = submitted ? request.getParameter("title") : editing ? existing.getTitle() : "";
String quantity = submitted ? request.getParameter("quantity") : editing ? java.math.BigDecimal.valueOf(existing.getRequiredQuantity()).stripTrailingZeros().toPlainString() : "";
String unit = submitted ? request.getParameter("unit") : editing ? existing.getUnit() : "";
String notes = submitted ? request.getParameter("notes") : editing ? existing.getDescription() : "";
String slots = submitted ? request.getParameter("slots") : "";
if (editing && !submitted) {
    StringBuilder times = new StringBuilder();
    for (TimeSlot slot : existing.getAvailableSlots()) {
        if (slot.getDateTime().isAfter(LocalDateTime.now())) {
            if (times.length() > 0) times.append(",");
            times.append(slot.getDateTime().toString());
        }
    }
    slots = times.toString();
}

// When the form comes back with an error, the fields keep what the user typed.
// A new need starts at the organization's own address.
String address = request.getParameter("deliveryAddress");
if (address == null) {
    address = editing ? existing.getDeliveryLocation() : organization.getAddress();
}
%>

<!doctype html>
<html lang="en">

<head>
    <%@ include file="head.jsp" %>
    <title><%= editing ? "Edit relief need" : "Publish a need" %> | ResQHub</title>
    <meta name="description" content="Publish or edit a relief need for a disaster event.">
    <script src="js/pages/slot-picker.js" defer></script>
    <script src="js/pages/need-form.js" defer></script>
</head>

<body data-role="hub">
    <a class="skip" href="#main">Skip to content</a>

    <jsp:include page="header.jsp">
        <jsp:param name="active" value="dashboard" />
    </jsp:include>

    <main class="wrap" id="main">
        <div class="flash" id="flash" aria-live="polite"></div>

        <section class="intro">
            <a class="back" href="dashboard"><span aria-hidden="true">←</span> Back to my organization</a>
            <h1 class="intro__title" id="form-title"><%= editing ? "Edit relief need" : "Publish a relief need" %></h1>
        </section>

        <section class="panel panel--form" id="need-panel" aria-labelledby="form-title" <%= notFound ? "hidden" : "" %>>
            <form class="form" id="need-form" method="post" action="publish" <%= saved ? "inert" : "" %>>
                <% if (editing) { %><input type="hidden" name="id" value="<%= existing.getId() %>"><% } %>
                <div class="formgrid">
                    <div class="field">
                        <label class="field__label" for="eventId">Disaster event</label>
                        <select class="input select" id="eventId" name="eventId" required>
                            <% for (Disaster disaster : disasters) { %>
                                <option value="<%= disaster.getId() %>" <%= disaster.getId().toString().equals(eventId) ? "selected" : "" %>><%= Html.esc(disaster.getTitle()) %></option>
                            <% } %>
                        </select>
                    </div>
                    <div class="field">
                        <label class="field__label" for="category">Category</label>
                        <select class="input select" id="category" name="category">
                            <option value="Goods" <%= "Goods".equals(category) ? "selected" : "" %>>Goods</option>
                            <option value="Volunteers" <%= "Volunteers".equals(category) ? "selected" : "" %>>Volunteers</option>
                        </select>
                    </div>
                    <div class="field wide">
                        <label class="field__label" for="title">Need title</label>
                        <input class="input" id="title" name="title" value="<%= Html.esc(title) %>" required maxlength="80" placeholder="e.g. Blankets">
                    </div>
                    <div class="field">
                        <label class="field__label" for="quantity">Required quantity</label>
                        <input class="input" id="quantity" name="quantity" value="<%= Html.esc(quantity) %>" type="number" min="<%= Math.max(1L, (long) Math.ceil(committed)) %>" max="100000" step="1" required aria-describedby="quantity-hint">
                        <p class="field__hint" id="quantity-hint" <%= committed == 0 ? "hidden" : "" %>><%= committed > 0 ? Html.number(committed) + " " + Html.esc(existing.getUnit()) + " are already received or pledged, so the quantity cannot go below " + Html.number(committed) + "." : "" %></p>
                    </div>
                    <div class="field">
                        <label class="field__label" for="unit">Unit</label>
                        <input class="input" id="unit" name="unit" value="<%= Html.esc(unit) %>" required maxlength="30" placeholder="items, cases, people">
                    </div>
                    <div class="field wide">
                        <label class="field__label" for="deliveryAddress">Delivery / meeting point</label>
                        <input class="input" id="deliveryAddress" name="deliveryAddress" value="<%= Html.esc(address) %>" required maxlength="250" placeholder="Street, number, city">
                    </div>
                    <div class="field wide">
                        <span class="field__label" id="slots-label">Available delivery times</span>
                        <div id="slot-picker" role="group" aria-labelledby="slots-label"></div>
                        <input type="hidden" id="slots" name="slots" value="<%= Html.esc(slots) %>">
                    </div>
                    <div class="field wide">
                        <label class="field__label" for="notes">Notes</label>
                        <textarea class="input" id="notes" name="notes" rows="2" maxlength="300" placeholder="Condition, sizes, additional information"><%= Html.esc(notes) %></textarea>
                    </div>
                </div>
                <div class="form-message" id="form-message" aria-live="polite">
                    <% if (request.getAttribute("error") != null) { %>
                        <p class="notice notice--error">${error}</p>
                    <% } %>
                </div>
                <div class="actions" <%= saved ? "hidden" : "" %>>
                    <button class="btn btn--loud btn--lg" type="submit" id="submit-need"><%= editing ? "Save changes" : "Publish need" %></button>
                    <a class="btn btn--ghost btn--lg" href="dashboard">Cancel</a>
                </div>
            </form>

            <div class="form-done" id="need-saved" <%= saved ? "" : "hidden" %>>
                <div class="form-done__box" id="need-saved-box" role="status" tabindex="-1" aria-labelledby="need-saved-title">
                    <h2 class="form-done__title" id="need-saved-title"><%= updated ? "Changes saved" : "Need published" %></h2>
                    <p class="form-done__text" id="need-saved-text"><%= Html.esc(request.getAttribute(updated ? "updatedNeed" : "publishedNeed")) %></p>
                    <div class="form-done__actions" id="need-saved-actions">
                        <% if (updated) { %>
                            <a class="btn btn--loud" href="dashboard">Back to my organization</a>
                            <a class="btn btn--ghost" href="home#needs">View on Home</a>
                            <a class="btn btn--ghost" href="publish?id=<%= existing.getId() %>">Keep editing</a>
                        <% } else { %>
                            <a class="btn btn--loud" href="publish">Publish another</a>
                            <a class="btn btn--ghost" href="home#needs">View on Home</a>
                        <% } %>
                    </div>
                </div>
            </div>
        </section>

        <section class="section" id="not-found" <%= notFound ? "" : "hidden" %>>
            <div class="empty">
                <p class="empty__title">Not authorized.</p>
                <p>This need does not exist or belongs to another organization.</p>
                <a class="btn" href="dashboard">Back to my organization</a>
            </div>
        </section>
    </main>

    <%@ include file="footer.jsp" %>
</body>

</html>
