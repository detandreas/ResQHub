<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page errorPage="error.jsp" %>
<%@ page import="java.util.List" %>
<%@ page import="resqhub.controllers.Html" %>
<%@ page import="resqhub.models.Disaster" %>
<%@ page import="resqhub.models.DisasterType" %>
<%@ page import="resqhub.models.Need" %>
<%@ page import="resqhub.models.Organization" %>
<%@ page import="resqhub.models.User" %>
<%
// The data comes from HomeServlet, so opening home.jsp directly goes there first
if (request.getAttribute("needs") == null) {
    response.sendRedirect("home");
    return;
}
User user = (User) session.getAttribute("authenticated_user");
boolean canOffer = user == null || "contributor".equals(user.getRole());
List<Need> needs = (List<Need>) request.getAttribute("needs");
List<Disaster> disasters = (List<Disaster>) request.getAttribute("disasters");
List<Organization> organizations = (List<Organization>) request.getAttribute("organizations");
%>

<!doctype html>
<html lang="en">

<head>
    <%@ include file="head.jsp" %>
    <title>ResQHub | Every need matters</title>
    <meta name="description" content="Find relief needs published by local organizations and pledge what you can give.">
    <script src="js/pages/home.js?v=${v}" defer></script>
</head>

<body data-role="${authenticated_user.organizationRepresentative ? 'hub' : 'citizen'}">
    <a class="skip" href="#main">Skip to content</a>

    <jsp:include page="header.jsp">
        <jsp:param name="active" value="home" />
    </jsp:include>

    <main class="wrap" id="main">
        <section class="hero" aria-labelledby="hero-title">
            <span class="hero__media" aria-hidden="true"></span>
            <div class="hero__content">
                <h1 id="hero-title">Every need<br>matters</h1>
                <p class="lede citizen-only">Find a specific request from a local organization and pledge exactly what you can give.</p>
                <p class="lede hub-only">Publish what your organization needs and follow every pledge until it arrives.</p>
                <div class="actions hub-only">
                    <a class="btn btn--loud btn--lg" href="publish">Publish a need <span aria-hidden="true">+</span></a>
                </div>
            </div>
            <dl class="hero__stats">
                <div><dt>Published needs</dt><dd><%= needs.size() %></dd></div>
                <div><dt>Disaster events</dt><dd><%= disasters.size() %></dd></div>
                <div><dt>Organizations</dt><dd><%= organizations.size() %></dd></div>
            </dl>
        </section>

        <section class="section" id="needs" aria-labelledby="needs-title">
            <div class="section__head">
                <div>
                    <h2 id="needs-title">Relief needs <span class="pill-num" title="Published needs"><%= needs.size() %></span></h2>
                    <p class="citizen-only">Find a specific request and offer the quantity you can provide.</p>
                    <p class="hub-only">Every published request from participating organizations.</p>
                </div>
            </div>

            <form class="toolbar" id="filters" role="search" aria-label="Filter needs">
                <div class="field field--grow">
                    <label class="field__label" for="search">Search</label>
                    <input class="input" id="search" type="search" placeholder="Needs, locations, organizations" autocomplete="off">
                </div>
                <div class="field">
                    <label class="field__label" for="category">Category</label>
                    <select class="input select" id="category">
                        <option value="All">All categories</option>
                        <option value="Goods">Goods</option>
                        <option value="Volunteers">Volunteers</option>
                    </select>
                </div>
                <div class="field">
                    <label class="field__label" for="disaster">Disaster</label>
                    <select class="input select" id="disaster">
                        <option value="All">All disasters</option>
                        <% for (Disaster disaster : disasters) { %>
                            <option value="<%= disaster.getId() %>"><%= Html.esc(disaster.getTitle()) %></option>
                        <% } %>
                    </select>
                </div>
            </form>

            <p class="results-count" id="result-count" aria-live="polite"></p>
            <div class="cards" id="results">
                <%
                for (Need need : needs) {
                    DisasterType type = need.getDisasterType();
                %>
                    <article class="card on-photo" data-category="<%= need.getCategory() %>" data-disaster="<%= need.getDisasterId() %>">
                        <span class="photo photo--<%= type == null ? "flood" : type.getPhoto() %>" aria-hidden="true"></span>
                        <div class="card__top"><span class="chip"><%= Html.esc(type) %></span></div>
                        <div class="card__body">
                            <div class="tags"><span class="tag"><%= need.getCategory() %></span></div>
                            <h3 class="card__title"><%= Html.esc(need.getTitle()) %></h3>
                            <p class="card__sub"><%= Html.esc(need.getOrganizationName()) %><br><%= Html.esc(need.getDisasterTitle()) %></p>
                            <div class="qty"><strong><%= Html.number(need.getRequiredQuantity()) %><small><%= Html.esc(need.getUnit()) %></small></strong></div>
                            <p class="card__meta">Requested quantity · <%= Html.esc(need.getDeliveryLocation()) %></p>
                            <% if (canOffer && need.getRemainingQuantity() >= 1) { %>
                                <div class="actions">
                                    <a class="btn btn--loud btn--sm" href="<%= response.encodeURL("offer?need=" + need.getId()) %>">Offer help <span class="arrow" aria-hidden="true">→</span></a>
                                </div>
                            <% } %>
                        </div>
                    </article>
                <% } %>
            </div>
            <div class="empty" id="no-results" hidden>No matching needs.</div>
        </section>
    </main>

    <%@ include file="footer.jsp" %>
</body>

</html>
