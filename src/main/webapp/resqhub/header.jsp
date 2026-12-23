<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="resqhub.controllers.Html" %>
<%@ page import="resqhub.models.User" %>
<% User user = (User) session.getAttribute("authenticated_user"); %>
<%-- Full paths, because the error page can appear under any URL --%>
<% String root = request.getContextPath() + "/resqhub"; %>
<!-- navigation bar --->

    <header class="topbar">
        <div class="topbar__inner">
            <a class="brand" href="<%= response.encodeURL(root + "/home") %>" aria-label="ResQHub home">
                <svg class="brand__mark" viewBox="0 0 48 48" aria-hidden="true">
                    <rect class="bm-bg" x="1.5" y="1.5" width="45" height="45" rx="12" />
                    <path class="bm-line" d="M11 24l9-9 7 7 7-7 5 5-12 12-7-7-5 5z" />
                    <path class="bm-spark" d="M24 28l5 5" />
                </svg>
                <span class="brand__name">ResQ<span>Hub</span></span>
            </a>
            <% if (!"true".equals(request.getParameter("bare"))) { %>
            <nav class="nav" aria-label="Main">
                <a href="<%= response.encodeURL(root + "/home") %>" ${param.active == 'home' ? 'aria-current="page"' : ''}>Home</a>
                <% if (user != null && user.isOrganizationRepresentative()) { %>
                <a class="hub-only" href="<%= response.encodeURL(root + "/dashboard") %>" ${param.active == 'dashboard' ? 'aria-current="page"' : ''}>My organization</a>
                <% } %>
                <a href="<%= response.encodeURL(root + "/disasters") %>" ${param.active == 'disasters' ? 'aria-current="page"' : ''}>Disasters</a>
            </nav>
            <div class="account">
                <% if (user == null) { %>
                    <a class="btn btn--ghost btn--sm" href="<%= response.encodeURL(root + "/login") %>">Sign in</a>
                <% } else { %>
                    <span class="account__who">
                        <strong><%= Html.esc(user.getFirstname() + " " + user.getLastname()) %></strong>
                        <small><%= user.isOrganizationRepresentative() ? "Organization Representative" : "Contributor" %></small>
                    </span>
                    <form method="post" action="<%= response.encodeURL(root + "/logout") %>">
                        <button class="btn btn--ghost btn--sm" type="submit">Log out</button>
                    </form>
                <% } %>
            </div>
            <% } %>
        </div>
    </header>

