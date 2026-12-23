<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page errorPage="error.jsp" %>
<%@ page import="java.util.List" %>
<%@ page import="resqhub.controllers.Html" %>
<%@ page import="resqhub.models.Disaster" %>
<%@ page import="resqhub.models.DisasterType" %>
<%
// The data comes from DisasterServlet, so opening disasters.jsp directly goes there first
if (request.getAttribute("disasters") == null) {
    response.sendRedirect("disasters");
    return;
}

List<Disaster> disasters = (List<Disaster>) request.getAttribute("disasters");
%>

<!doctype html>
<html lang="en">

<head>
    <%@ include file="head.jsp" %>
    <title>Disasters | ResQHub</title>
    <meta name="description" content="Disaster events and the organizations publishing needs for them.">
</head>

<body data-role="${authenticated_user.organizationRepresentative ? 'hub' : 'citizen'}">
    <a class="skip" href="#main">Skip to content</a>

    <jsp:include page="header.jsp">
        <jsp:param name="active" value="disasters" />
    </jsp:include>

    <main class="wrap" id="main">
        <section class="intro">
            <h1 class="intro__title">Disaster events</h1>
            <p class="intro__text">Explore incidents and see the needs published by participating organizations.</p>
        </section>

        <% if (disasters.isEmpty()) { %>
            <div class="empty">No disaster events yet.</div>
        <% } %>

        <div class="cards">
            <%
            for (Disaster disaster : disasters) {
                DisasterType type = disaster.getType();
                String photo = type == null ? "flood" : type.getPhoto();
                // The earthquake photo is called "quake" but its icon is earthquake.svg
                String icon = photo.equals("quake") ? "earthquake" : photo;
                int requests = disaster.getPublishedRequestCount();
            %>
                <article class="card card--event on-photo">
                    <span class="photo photo--<%= photo %>" aria-hidden="true"></span>
                    <div class="card__top">
                        <span class="chip"><img src="icons/<%= icon %>.svg" alt=""><%= Html.esc(type) %></span>
                        <span class="chip chip--glass"><%= Html.date(disaster.getReportedDate()) %></span>
                    </div>
                    <div class="card__body">
                        <h2 class="card__title"><%= Html.esc(disaster.getTitle()) %></h2>
                        <p class="card__sub"><%= Html.esc(disaster.getCity()) %>, <%= Html.esc(disaster.getCountry()) %></p>
                        <p class="card__desc"><%= Html.esc(disaster.getDescription()) %></p>
                        <dl class="mini-stats">
                            <div><dt>Open needs</dt><dd><%= disaster.getOpenNeedCount() %></dd></div>
                            <div><dt>Organizations</dt><dd><%= disaster.getOrganizationCount() %></dd></div>
                        </dl>
                        <div class="card__foot">
                            <span class="card__place"><%= requests %> published <%= requests == 1 ? "request" : "requests" %></span>
                            <a class="btn btn--light btn--sm" href="disaster?id=<%= disaster.getId() %>">View details <span class="arrow" aria-hidden="true">→</span></a>
                        </div>
                    </div>
                </article>
            <% } %>
        </div>
    </main>

    <%@ include file="footer.jsp" %>
</body>

</html>
