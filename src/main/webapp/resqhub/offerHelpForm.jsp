<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page errorPage="error.jsp" %>
<%@ page import="java.util.List,java.time.format.DateTimeFormatter,java.util.Locale" %>
<%@ page import="resqhub.controllers.Html,resqhub.controllers.OfferServlet" %>
<%@ page import="resqhub.models.Need,resqhub.models.Pledge,resqhub.models.TimeSlot,resqhub.models.User,resqhub.models.DisasterType" %>
<%!
private String field(javax.servlet.http.HttpServletRequest request, String name, String fallback) {
    String value = request.getParameter(name);
    return Html.esc(value == null ? fallback : value);
}
%>
<%
OfferServlet.Receipt receipt = (OfferServlet.Receipt) request.getAttribute("receipt");
Need need = receipt == null ? (Need) request.getAttribute("need") : receipt.need;
if (need == null) {
    response.sendRedirect(response.encodeRedirectURL("home"));
    return;
}
DisasterType type = need.getDisasterType();
String photo = type == null ? "flood" : type.getPhoto();
String unit = Html.esc(need.getUnit());
DateTimeFormatter slotFormat = DateTimeFormatter.ofPattern("EEE, d MMM yyyy · HH:mm", Locale.ENGLISH);
String homeUrl = response.encodeURL("home") + "#needs";
String disasterUrl = response.encodeURL("disaster?id=" + need.getDisasterId());
%>
<!doctype html>
<html lang="en">
<head>
    <%@ include file="head.jsp" %>
    <title><%= receipt == null ? "Offer help" : "Pledge received" %> | ResQHub</title>
    <meta name="description" content="Pledge a quantity for a relief need.">
</head>
<body data-role="citizen">
    <a class="skip" href="#main">Skip to content</a>
    <jsp:include page="header.jsp">
        <jsp:param name="active" value="home" />
    </jsp:include>

    <main class="wrap" id="main">
    <% if (receipt == null) {
        User contributor = (User) request.getAttribute("contributor");
        List<TimeSlot> slots = (List<TimeSlot>) request.getAttribute("slots");
        double remaining = need.getRemainingQuantity();
        long max = (long) Math.floor(remaining);
        boolean closed = max < 1 || slots.isEmpty();
        String disabled = closed ? "disabled" : "";
        String fullname = contributor.getFirstname() + " " + contributor.getLastname();
        String selectedSlot = request.getParameter("slot");
    %>
        <section class="intro">
            <a class="back" href="<%= homeUrl %>"><span aria-hidden="true">←</span> Back to needs</a>
            <h1 class="intro__title">Offer help</h1>
        </section>

        <div class="two" id="offer-view">
            <section class="panel panel--photo on-photo" aria-labelledby="need-title">
                <span class="photo photo--<%= photo %>" aria-hidden="true"></span>
                <div class="panel__top">
                    <span class="chip"><%= Html.esc(type) %></span>
                    <span class="tag"><%= Html.esc(need.getCategory()) %></span>
                </div>
                <h2 class="panel__title panel__title--lg" id="need-title"><%= Html.esc(need.getTitle()) %></h2>
                <p class="panel__sub"><%= Html.esc(need.getDisasterTitle()) %> · <%= Html.esc(need.getOrganizationName()) %></p>
                <div class="callout">
                    <svg class="callout__icon" viewBox="0 0 24 24" aria-hidden="true"><path d="M12 22s7-6.2 7-12a7 7 0 1 0-14 0c0 5.8 7 12 7 12z" /><circle cx="12" cy="10" r="2.6" /></svg>
                    <div>
                        <p class="callout__label">Delivery / meeting point</p>
                        <p class="callout__text"><%= Html.esc(need.getDeliveryLocation()) %></p>
                    </div>
                </div>
                <dl class="facts">
                    <div><dt>Requested</dt><dd><%= Html.number(need.getRequiredQuantity()) %> <%= unit %></dd></div>
                    <div><dt>Received</dt><dd><%= Html.number(need.getReceivedQuantity()) %></dd></div>
                    <div><dt>Available</dt><dd><%= Html.number(remaining) %> <%= unit %></dd></div>
                </dl>
                <p class="panel__notes"><%= Html.esc(need.getDescription()) %></p>
            </section>

            <section class="panel" aria-labelledby="pledge-title">
                <h2 class="panel__title" id="pledge-title">Your pledge</h2>
                <p class="panel__sub">Choose how much you can contribute and a convenient delivery time.</p>
                <form class="form" id="offer-form" method="post" action="<%= response.encodeURL("offer") %>">
                    <input type="hidden" name="need" value="<%= need.getId() %>">
                    <input type="hidden" name="token" value="<%= Html.esc(session.getAttribute("offerToken")) %>">
                    <div class="field">
                        <label class="field__label" for="qty">Quantity (<%= unit %>)</label>
                        <input class="input" id="qty" name="quantity" type="number" min="1" max="<%= max %>" step="1" required
                               value="<%= field(request, "quantity", "1") %>" aria-describedby="qty-hint" <%= disabled %>>
                        <p class="field__hint" id="qty-hint"><%= max >= 1 ? "You can pledge up to " + max + " " + unit + "." : "This need has no available whole units." %></p>
                    </div>
                    <p class="field__hint">You can edit your contact details for this offer. Your account details will not change.</p>
                    <div class="field">
                        <label class="field__label" for="name">Full name</label>
                        <input class="input" id="name" name="name" required maxlength="200" autocomplete="name"
                               value="<%= field(request, "name", fullname) %>" <%= disabled %>>
                    </div>
                    <div class="field">
                        <label class="field__label" for="email">Email</label>
                        <input class="input" id="email" name="email" type="email" required maxlength="150" autocomplete="email"
                               value="<%= field(request, "email", contributor.getEmail()) %>" <%= disabled %>>
                    </div>
                    <div class="field">
                        <label class="field__label" for="phone">Phone</label>
                        <input class="input" id="phone" name="phone" type="tel" autocomplete="tel" maxlength="20" required
                               value="<%= field(request, "phone", contributor.getPhone()) %>" <%= disabled %>>
                    </div>
                    <div class="field">
                        <span class="field__label" id="slot-label">Choose a delivery time</span>
                        <div class="choices" id="delivery-slots" role="radiogroup" aria-labelledby="slot-label">
                            <% for (TimeSlot slot : slots) { %>
                                <label class="choice">
                                    <input type="radio" name="slot" value="<%= slot.getId() %>" required
                                           <%= slot.getId().toString().equals(selectedSlot) ? "checked" : "" %> <%= disabled %>>
                                    <span><%= slot.getDateTime().format(slotFormat) %></span>
                                </label>
                            <% } %>
                            <% if (slots.isEmpty()) { %>
                                <p class="field__hint">No delivery times are available right now. The organization needs to add new ones.</p>
                            <% } %>
                        </div>
                    </div>
                    <div class="form-message" aria-live="polite">
                        <% if (request.getAttribute("error") != null) { %>
                            <p class="notice notice--error"><%= Html.esc(request.getAttribute("error")) %></p>
                        <% } %>
                    </div>
                    <div class="actions">
                        <button class="btn btn--loud btn--lg" type="submit" <%= disabled %>>Submit offer <span class="arrow" aria-hidden="true">→</span></button>
                        <a class="btn btn--ghost btn--lg" href="<%= homeUrl %>">Cancel</a>
                    </div>
                </form>
            </section>
        </div>
    <% } else {
        Pledge pledge = receipt.pledge;
        String amount = Html.number(pledge.getQuantity()) + " " + unit;
        String when = receipt.deliveryTime.format(slotFormat);
    %>
        <section class="pledge-done" aria-labelledby="offer-success-title">
            <div class="pledge-done__card" role="status">
                <header class="pledge-done__head on-photo">
                    <span class="photo photo--<%= photo %>" aria-hidden="true"></span>
                    <svg class="pledge-done__check" viewBox="0 0 52 52" aria-hidden="true">
                        <circle cx="26" cy="26" r="25" />
                        <path d="M15 27.5l8 8 14.5-16.5" />
                    </svg>
                    <p class="pledge-done__eyebrow">Pledge received</p>
                    <h1 class="pledge-done__title" id="offer-success-title">Thank you!</h1>
                    <p class="pledge-done__lead">Your pledge of <%= amount %> for “<%= Html.esc(need.getTitle()) %>” has been sent to <%= Html.esc(need.getOrganizationName()) %>.</p>
                </header>
                <div class="pledge-done__body">
                    <dl class="receipt" aria-label="Your pledge">
                        <div class="receipt__row receipt__row--main"><dt>Your pledge</dt><dd><%= amount %></dd></div>
                        <div class="receipt__row"><dt>Need</dt><dd><%= Html.esc(need.getTitle()) %></dd></div>
                        <div class="receipt__row"><dt>Organization</dt><dd><%= Html.esc(need.getOrganizationName()) %></dd></div>
                        <div class="receipt__row"><dt>Delivery time</dt><dd><%= when %></dd></div>
                        <div class="receipt__row"><dt>Delivery point</dt><dd><%= Html.esc(need.getDeliveryLocation()) %></dd></div>
                        <div class="receipt__row"><dt>Status</dt><dd><span class="status status--pending">Pending confirmation</span></dd></div>
                        <div class="receipt__row"><dt>Reference</dt><dd>#<%= pledge.getId() %></dd></div>
                    </dl>
                    <h2 class="pledge-done__next">What happens next</h2>
                    <ol class="steps">
                        <li class="steps__item is-done"><strong>Pledge recorded.</strong> We saved it under <%= Html.esc(pledge.getContributorEmail()) %>.</li>
                        <li class="steps__item is-next"><strong>Bring it over.</strong> <%= when %>, at <%= Html.esc(need.getDeliveryLocation()) %>.</li>
                        <li class="steps__item"><strong>Receipt confirmation.</strong> <%= Html.esc(need.getOrganizationName()) %> will confirm receipt once your contribution has been delivered.</li>
                    </ol>
                    <div class="form-done__actions pledge-done__actions">
                        <a class="btn btn--loud" href="<%= homeUrl %>">Explore more needs</a>
                        <a class="btn btn--ghost" href="<%= disasterUrl %>">Back to disaster</a>
                    </div>
                </div>
            </div>
        </section>
    <% } %>
    </main>
    <%@ include file="footer.jsp" %>
</body>
</html>
