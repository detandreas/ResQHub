<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="resqhub.controllers.Html" %>
<%@ page import="resqhub.models.Disaster" %>
<%@ page import="resqhub.models.Organization" %>
<%
// The data comes from RegisterNeedServlet, so opening need-form.jsp directly goes there first
if (request.getAttribute("disasters") == null) {
    response.sendRedirect("publish");
    return;
}
List<Disaster> disasters = (List<Disaster>) request.getAttribute("disasters");
Organization organization = (Organization) request.getAttribute("organization");
boolean published = request.getAttribute("publishedNeed") != null;

// When the form comes back with an error, the fields keep what the user typed.
// A new need starts at the organization's own address.
String address = request.getParameter("deliveryAddress");
if (address == null) {
    address = organization.getAddress();
}
%>

<!doctype html>
<html lang="en">

<head>
    <%@ include file="head.jsp" %>
    <title>Publish a need | ResQHub</title>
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
            <h1 class="intro__title" id="form-title">Publish a relief need</h1>
        </section>

        <section class="panel panel--form" id="need-panel" aria-labelledby="form-title">
            <form class="form" id="need-form" method="post" action="publish" <%= published ? "inert" : "" %>>
                <div class="formgrid">
                    <div class="field">
                        <label class="field__label" for="eventId">Disaster event</label>
                        <select class="input select" id="eventId" name="eventId" required>
                            <% for (Disaster disaster : disasters) { %>
                                <option value="<%= disaster.getId() %>" <%= disaster.getId().toString().equals(request.getParameter("eventId")) ? "selected" : "" %>><%= Html.esc(disaster.getTitle()) %></option>
                            <% } %>
                        </select>
                    </div>
                    <div class="field">
                        <label class="field__label" for="category">Category</label>
                        <select class="input select" id="category" name="category">
                            <option value="Goods">Goods</option>
                            <option value="Volunteers" ${param.category == 'Volunteers' ? 'selected' : ''}>Volunteers</option>
                        </select>
                    </div>
                    <div class="field wide">
                        <label class="field__label" for="title">Need title</label>
                        <input class="input" id="title" name="title" value="<%= Html.esc(request.getParameter("title")) %>" required maxlength="80" placeholder="e.g. Blankets">
                    </div>
                    <div class="field">
                        <label class="field__label" for="quantity">Required quantity</label>
                        <input class="input" id="quantity" name="quantity" value="<%= Html.esc(request.getParameter("quantity")) %>" type="number" min="1" max="100000" step="1" required aria-describedby="quantity-hint">
                        <p class="field__hint" id="quantity-hint" hidden></p>
                    </div>
                    <div class="field">
                        <label class="field__label" for="unit">Unit</label>
                        <input class="input" id="unit" name="unit" value="<%= Html.esc(request.getParameter("unit")) %>" required maxlength="30" placeholder="items, cases, people">
                    </div>
                    <div class="field wide">
                        <label class="field__label" for="deliveryAddress">Delivery / meeting point</label>
                        <input class="input" id="deliveryAddress" name="deliveryAddress" value="<%= Html.esc(address) %>" required maxlength="250" placeholder="Street, number, city">
                    </div>
                    <div class="field wide">
                        <span class="field__label" id="slots-label">Available delivery times</span>
                        <div id="slot-picker" role="group" aria-labelledby="slots-label"></div>
                        <input type="hidden" id="slots" name="slots" value="<%= Html.esc(request.getParameter("slots")) %>">
                    </div>
                    <div class="field wide">
                        <label class="field__label" for="notes">Notes</label>
                        <textarea class="input" id="notes" name="notes" rows="2" maxlength="300" placeholder="Condition, sizes, additional information"><%= Html.esc(request.getParameter("notes")) %></textarea>
                    </div>
                </div>
                <div class="form-message" id="form-message" aria-live="polite">
                    <% if (request.getAttribute("error") != null) { %>
                        <p class="notice notice--error">${error}</p>
                    <% } %>
                </div>
                <div class="actions" <%= published ? "hidden" : "" %>>
                    <button class="btn btn--loud btn--lg" type="submit" id="submit-need">Publish need</button>
                    <a class="btn btn--ghost btn--lg" href="dashboard">Cancel</a>
                </div>
            </form>

            <div class="form-done" id="need-saved" <%= published ? "" : "hidden" %>>
                <div class="form-done__box" id="need-saved-box" role="status" tabindex="-1" aria-labelledby="need-saved-title">
                    <h2 class="form-done__title" id="need-saved-title">Need published</h2>
                    <p class="form-done__text" id="need-saved-text"><%= Html.esc(request.getAttribute("publishedNeed")) %></p>
                    <div class="form-done__actions" id="need-saved-actions">
                        <a class="btn btn--loud" href="publish">Publish another</a>
                        <a class="btn btn--ghost" href="home">View on Home</a>
                    </div>
                </div>
            </div>
        </section>

        <section class="section" id="not-found" hidden>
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
