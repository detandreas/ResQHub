<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page errorPage="error.jsp" %>
<%@ page import="resqhub.controllers.Html" %>
<%@ page import="resqhub.controllers.OfferServlet" %>
<%
// If the form comes back with an error, the fields keep what the user typed (except the password)
Integer offerNeed = OfferServlet.positiveId(request.getParameter("offerNeed"));
boolean isHub = "hub".equals(request.getParameter("role"));
%>

<!doctype html>
<html lang="en">

<head>
    <%@ include file="head.jsp" %>
    <title>Create an account | ResQHub</title>
    <meta name="description" content="Create a ResQHub account as a contributor or as an organization representative.">
    <script src="js/pages/register.js?v=${v}" defer></script>
    <script src="js/password.js?v=${v}" defer></script>
</head>

<body>
    <a class="skip" href="#main">Skip to content</a>

    <jsp:include page="header.jsp">
        <jsp:param name="bare" value="true" />
    </jsp:include>

    <main class="wrap" id="main">
        <div class="login">
            <section class="login__media on-photo" aria-label="About ResQHub">
                <span class="photo photo--hero" aria-hidden="true"></span>
                <div>
                    <p class="login__title">Every need<br>matters</p>
                </div>
            </section>

            <section class="panel login__panel" aria-labelledby="register-title">
                <h1 class="panel__title panel__title--lg" id="register-title">Create an account</h1>

                <form class="form" id="register-form" method="post" action="<%= response.encodeURL("register") %>">
                    <% if (offerNeed != null) { %>
                        <input type="hidden" name="offerNeed" value="<%= offerNeed %>">
                        <p class="notice notice--info">Create a contributor account to offer help. You will return to the selected need.</p>
                    <% } %>
                    <div class="field">
                        <label class="field__label" for="role">Account type</label>
                        <select class="input select" id="role" name="role" required>
                            <option value="citizen">Contributor</option>
                            <option value="hub" <%= isHub ? "selected" : "" %>>Organization</option>
                        </select>
                    </div>
                    <div class="formgrid">
                        <div class="field">
                            <label class="field__label" for="firstName">First name</label>
                            <input class="input" id="firstName" name="firstName" value="<%= Html.esc(request.getParameter("firstName")) %>" maxlength="60" autocomplete="given-name" required>
                        </div>
                        <div class="field">
                            <label class="field__label" for="lastName">Last name</label>
                            <input class="input" id="lastName" name="lastName" value="<%= Html.esc(request.getParameter("lastName")) %>" maxlength="60" autocomplete="family-name" required>
                        </div>
                        <div class="field">
                            <label class="field__label" for="email">Email</label>
                            <input class="input" id="email" name="email" value="<%= Html.esc(request.getParameter("email")) %>" type="email" maxlength="120" autocomplete="email" required>
                        </div>
                        <div class="field">
                            <label class="field__label" for="phone">Phone</label>
                            <input class="input" id="phone" name="phone" value="<%= Html.esc(request.getParameter("phone")) %>" type="tel" maxlength="25" autocomplete="tel" required>
                        </div>
                        <div class="field wide">
                            <label class="field__label" for="password">Password (at least 6 characters)</label>
                            <div class="password">
                                <input class="input" id="password" name="password" type="password" minlength="6" maxlength="64" autocomplete="new-password" required>
                            </div>
                        </div>
                    </div>
                    <div id="organization-fields" <%= isHub ? "" : "hidden" %>>
                        <div class="field">
                            <label class="field__label" for="organizationName">Organization name</label>
                            <input class="input" id="organizationName" name="organizationName" value="<%= Html.esc(request.getParameter("organizationName")) %>" maxlength="100">
                        </div>
                        <div class="field">
                            <label class="field__label" for="organizationAddress">Organization address</label>
                            <input class="input" id="organizationAddress" name="organizationAddress" value="<%= Html.esc(request.getParameter("organizationAddress")) %>" maxlength="200" placeholder="Street, number, city">
                        </div>
                    </div>
                    <div class="form-message" id="form-message" aria-live="polite">
                        <% if (request.getAttribute("error") != null) { %>
                            <p class="notice notice--error">${error}</p>
                        <% } %>
                    </div>
                    <div class="actions">
                        <button class="btn btn--loud btn--lg btn--block" type="submit">Create account</button>
                    </div>
                </form>
                <p class="account-prompt">Already have an account? <a href="<%= response.encodeURL("login" + (offerNeed == null ? "" : "?offerNeed=" + offerNeed)) %>">Sign in</a></p>
            </section>
        </div>
    </main>

    <%@ include file="footer.jsp" %>
</body>

</html>
