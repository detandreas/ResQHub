<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page errorPage="error.jsp" %>
<%@ page import="java.util.List" %>
<%@ page import="resqhub.controllers.Html" %>
<%@ page import="resqhub.models.Need" %>
<%@ page import="resqhub.models.Organization" %>
<%
// The data comes from DashboardServlet, so opening dashboard.jsp directly goes there first
if (request.getAttribute("needs") == null) {
    response.sendRedirect("dashboard");
    return;
}
List<Need> needs = (List<Need>) request.getAttribute("needs");
Organization organization = (Organization) request.getAttribute("organization");
%>

<!doctype html>
<html lang="en">

<head>
    <%@ include file="head.jsp" %>
    <title>My organization | ResQHub</title>
    <meta name="description" content="Publish needs and confirm deliveries for your organization.">
</head>

<body data-role="hub">
    <a class="skip" href="#main">Skip to content</a>

    <jsp:include page="header.jsp">
        <jsp:param name="active" value="dashboard" />
    </jsp:include>

    <main class="wrap" id="main">
        <section class="intro">
            <h1 class="intro__title"><%= Html.esc(organization.getName()) %></h1>
            <p class="intro__text">Publish needs and confirm deliveries.</p>
            <div class="intro__actions">
                <a class="btn btn--loud btn--lg" href="publish">Publish a need <span aria-hidden="true">+</span></a>
            </div>
        </section>

        <div class="stats">
            <div class="stat">
                <p class="stat__value"><%= needs.size() %></p>
                <p class="stat__label">Published needs</p>
            </div>
            <div class="stat">
                <p class="stat__value">${pendingCount}</p>
                <p class="stat__label">Pending offers</p>
            </div>
            <div class="stat">
                <p class="stat__value">${receivedCount}</p>
                <p class="stat__label">Confirmed receipts</p>
            </div>
        </div>

        <section class="section" aria-labelledby="hub-needs-title">
            <div class="section__head">
                <h2 id="hub-needs-title">Your organization's needs</h2>
            </div>
            <div class="rows">
                <% if (needs.isEmpty()) { %>
                    <div class="empty">
                        <p class="empty__title">No requests yet.</p>
                        <p>Publish your first need so contributors can pledge.</p>
                        <a class="btn btn--loud" href="publish">Publish a need</a>
                    </div>
                <% } %>
                <%
                for (Need need : needs) {
                    String status = need.getStatus();
                    String statusLabel = status.equals("completed") ? "Completed"
                        : status.equals("pledged") ? "Fully pledged" : "Available";
                    boolean hasNotes = need.getDescription() != null && need.getDescription().length() > 0;
                    int percent = need.getReceivedPercent();
                %>
                    <article class="row">
                        <div class="row__main">
                            <div class="tags">
                                <span class="tag"><%= need.getCategory() %></span>
                                <span class="status status--<%= status %>"><%= statusLabel %></span>
                            </div>
                            <h3 class="row__title"><%= Html.esc(need.getTitle()) %></h3>
                            <p class="row__sub"><%= Html.esc(need.getDisasterTitle()) %><%= hasNotes ? " · " + Html.esc(need.getDescription()) : "" %></p>
                            <progress class="bar" value="<%= percent %>" max="100" aria-label="<%= percent %>% received"><%= percent %>%</progress>
                            <p class="row__meta">
                                <%= Html.number(need.getReceivedQuantity()) %> received
                                · <%= Html.number(need.getPendingQuantity()) %> pending
                                · <%= Html.number(need.getRequiredQuantity()) %> <%= Html.esc(need.getUnit()) %> requested
                            </p>
                        </div>
                        <div class="row__side">
                            <strong class="row__qty"><%= Html.number(need.getRemainingQuantity()) %><small><%= Html.esc(need.getUnit()) %></small></strong>
                            <a class="btn btn--sm" href="publish?id=<%= need.getId() %>">Edit need</a>
                        </div>
                    </article>
                <% } %>
            </div>
        </section>
    </main>

    <%@ include file="footer.jsp" %>
</body>

</html>
