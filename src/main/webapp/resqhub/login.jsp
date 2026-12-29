<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page errorPage="error.jsp" %>
<%@ page import="resqhub.controllers.OfferServlet" %>
<% Integer offerNeed = OfferServlet.positiveId(request.getParameter("offerNeed")); %>

<!doctype html>
<html lang="en">

<head>
    <%@ include file="head.jsp" %>
    <title>Sign in | ResQHub</title>
    <meta name="description" content="Sign in to ResQHub as a contributor or as an organization representative.">
    <script src="js/password.js?v=${v}" defer></script>
</head>

<body>
    <a class="skip" href="#main">Skip to content</a>

    <jsp:include page="header.jsp">
        <jsp:param name="bare" value="true"/>
    </jsp:include>

    <main class="wrap" id="main">
        <div class="login">
            <section class="login__media on-photo" aria-label="About ResQHub">
                <span class="photo photo--hero" aria-hidden="true"></span>
                <div>
                    <p class="login__title">Every need<br>matters</p>
                </div>
            </section>

            <section class="panel login__panel" aria-labelledby="login-title">
                <h1 class="panel__title panel__title--lg" id="login-title">Sign in</h1>

                <form class="form" id="login-form" method="post" action="<%= response.encodeURL("login") %>">
                    <% if (offerNeed != null) { %>
                        <input type="hidden" name="offerNeed" value="<%= offerNeed %>">
                        <p class="notice notice--info">Sign in as a contributor to continue your offer.</p>
                    <% } %>
                    <div class="field">
                        <label class="field__label" for="email">Email</label>
                        <input class="input" id="email" name="email" type="email" required maxlength="120" autocomplete="username" autocapitalize="none" spellcheck="false">
                    </div>
                    <div class="field">
                        <label class="field__label" for="password">Password</label>
                        <div class="password">
                            <input class="input" id="password" name="password" type="password" required maxlength="64" autocomplete="current-password">
                        </div>
                    </div>
                    <div class="form-message" id="form-message" aria-live="polite">
                        <% if (request.getAttribute("error") != null) { %>
                            <p class="notice notice--error">${error}</p>
                        <% } %>
                    </div>
                    <div class="actions">
                        <button class="btn btn--loud btn--lg login__submit" type="submit">Sign in <span class="arrow" aria-hidden="true">→</span></button>
                    </div>
                </form>
                <div class="guest-entry">
                    <a class="btn btn--ghost btn--lg" href="home">Continue as Guest</a>
                </div>
                <p class="account-prompt">Don't have an account? <a href="<%= response.encodeURL("register" + (offerNeed == null ? "" : "?offerNeed=" + offerNeed)) %>">Register now</a></p>
            </section>
        </div>
    </main>

    <%@ include file="footer.jsp" %>
</body>

</html>
