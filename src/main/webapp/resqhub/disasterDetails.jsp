<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page errorPage="error.jsp" %>
<%@ page import="java.util.ArrayList" %>
<%@ page import="java.util.List" %>
<%@ page import="resqhub.controllers.Html" %>
<%@ page import="resqhub.models.Disaster" %>
<%@ page import="resqhub.models.DisasterType" %>
<%@ page import="resqhub.models.Need" %>
<%@ page import="resqhub.models.Organization" %>
<%@ page import="resqhub.models.User" %>
<%
// The data comes from DisasterDetailsServlet, which needs an id, so opening disasterDetails.jsp directly goes to the list
if (request.getAttribute("disaster") == null) {
    response.sendRedirect("disasters");
    return;
}

Disaster disaster = (Disaster) request.getAttribute("disaster");
List<Organization> organizations = (List<Organization>) request.getAttribute("organizations");
List<Need> needs = (List<Need>) request.getAttribute("needs");
User user = (User) session.getAttribute("authenticated_user");
// Contributors and visitors who have not signed in can offer help; representatives can't
boolean canOffer = user == null || !user.isOrganizationRepresentative();

DisasterType type = disaster.getType();
String photo = type == null ? "flood" : type.getPhoto();
// The earthquake photo is called "quake" but its icon is earthquake.svg
String icon = photo.equals("quake") ? "earthquake" : photo;
%>

<!doctype html>
<html lang="en">

<head>
    <%@ include file="head.jsp" %>
    <title><%= Html.esc(disaster.getTitle()) %> | ResQHub</title>
    <meta name="description" content="A disaster event and the needs published for it, grouped by organization.">
</head>

<body data-role="${authenticated_user.organizationRepresentative ? 'hub' : 'citizen'}">
    <a class="skip" href="#main">Skip to content</a>

    <jsp:include page="header.jsp">
        <jsp:param name="active" value="disasters" />
    </jsp:include>

    <main class="wrap" id="main">
        <section class="banner on-photo on-photo--side" aria-labelledby="event-title">
            <span class="photo photo--<%= photo %>" aria-hidden="true"></span>
            <div class="banner__top">
                <a class="back" href="disasters"><span aria-hidden="true">←</span> All disasters</a>
                <span class="chip"><img src="icons/<%= icon %>.svg" alt=""><%= Html.esc(type) %></span>
            </div>
            <div>
                <h1 class="banner__title" id="event-title"><%= Html.esc(disaster.getTitle()) %></h1>
                <p class="banner__text"><%= Html.esc(disaster.getDescription()) %></p>
            </div>
            <dl class="facts facts--4">
                <div><dt>Location</dt><dd><%= Html.esc(disaster.getCity()) %>, <%= Html.esc(disaster.getCountry()) %></dd></div>
                <div><dt>Reported</dt><dd><%= Html.date(disaster.getReportedDate()) %></dd></div>
                <div><dt>Published needs</dt><dd><%= needs.size() %></dd></div>
                <div><dt>Organizations</dt><dd><%= organizations.size() %></dd></div>
            </dl>
        </section>

        <section class="section" aria-labelledby="needs-title">
            <div class="section__head">
                <div>
                    <h2 id="needs-title">Needs by organization</h2>
                    <p>
                        <%= needs.size() %> published <%= needs.size() == 1 ? "request" : "requests" %>
                        from <%= organizations.size() %> <%= organizations.size() == 1 ? "organization" : "organizations" %>
                    </p>
                </div>
                <a class="btn btn--ghost btn--sm" href="disasters">Back to events</a>
            </div>

            <% if (needs.isEmpty()) { %>
                <div class="empty">
                    <p class="empty__title">No needs published yet.</p>
                    <p>Organizations have not posted requests for this event.</p>
                </div>
            <% } %>

            <%
            for (Organization organization : organizations) {
                List<Need> organizationNeeds = new ArrayList<Need>();
                for (Need need : needs) {
                    if (need.getOrgId().equals(organization.getId())) {
                        organizationNeeds.add(need);
                    }
                }
                // Representatives can edit only the needs of their own organization
                boolean canEdit = user != null && user.isOrganizationRepresentative()
                    && user.getOrganizationId().equals(organization.getId());
            %>
                <section class="hub-group" aria-label="<%= Html.esc(organization.getName()) %>">
                    <header class="hub-group__head">
                        <div>
                            <h3 class="hub-group__name"><%= Html.esc(organization.getName()) %></h3>
                            <a class="hub-group__mail" href="mailto:<%= Html.esc(organization.getEmail()) %>"><%= Html.esc(organization.getEmail()) %></a>
                        </div>
                        <span class="hub-group__count"><%= organizationNeeds.size() %> <%= organizationNeeds.size() == 1 ? "need" : "needs" %></span>
                    </header>
                    <div class="rows">
                        <%
                        for (Need need : organizationNeeds) {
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
                                    <h4 class="row__title"><%= Html.esc(need.getTitle()) %></h4>
                                    <% if (hasNotes) { %>
                                        <p class="row__sub"><%= Html.esc(need.getDescription()) %></p>
                                    <% } %>
                                    <progress class="bar" value="<%= percent %>" max="100" aria-label="<%= percent %>% received"><%= percent %>%</progress>
                                    <p class="row__meta">
                                        <%= Html.number(need.getReceivedQuantity()) %> received
                                        · <%= Html.number(need.getPendingQuantity()) %> pending
                                        · <%= Html.number(need.getRequiredQuantity()) %> <%= Html.esc(need.getUnit()) %> requested
                                    </p>
                                </div>
                                <div class="row__side">
                                    <strong class="row__qty"><%= Html.number(need.getRemainingQuantity()) %><small><%= Html.esc(need.getUnit()) %></small></strong>
                                    <% if (canEdit) { %>
                                        <a class="btn btn--sm" href="publish?id=<%= need.getId() %>">Edit need</a>
                                    <% } else if (canOffer && need.getRemainingQuantity() > 0) { %>
                                        <a class="btn btn--loud btn--sm" href="offer?need=<%= need.getId() %>">Offer help <span class="arrow" aria-hidden="true">→</span></a>
                                    <% } %>
                                </div>
                            </article>
                        <% } %>
                    </div>
                </section>
            <% } %>
        </section>
    </main>

    <%@ include file="footer.jsp" %>
</body>

</html>
