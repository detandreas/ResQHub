<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.*,resqhub.models.*" %>
<%! private String esc(Object o){return o==null?"":o.toString().replace("&","&amp;").replace("<","&lt;").replace(">","&gt;").replace("\"","&quot;").replace("'","&#39;");} %>
<% String base=request.getContextPath()+"/resqhub"; User user=(User)session.getAttribute("authenticated_user"); boolean hub=user!=null && "organization representative".equals(user.getRole()); List<Need> needs=(List<Need>)request.getAttribute("needs"); %>
<% Organization org=(Organization)request.getAttribute("organization"); %>
<!doctype html>
<html lang="en">

<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>My organization | ResQHub</title>
    <meta name="description" content="Publish needs and confirm deliveries for your organization.">
    <link rel="icon" type="image/svg+xml" href="<%=base%>/icons/favicon.svg">
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700;800&display=swap">
    <link rel="stylesheet" href="<%=base%>/css/styles.css">
</head>

<body data-role="<%=hub?"hub":"citizen"%>">
    <a class="skip" href="#main">Skip to content</a>

    <header class="topbar">
        <div class="topbar__inner">
            <a class="brand" href="<%=base%>/home" aria-label="ResQHub home">
                <svg class="brand__mark" viewBox="0 0 48 48" aria-hidden="true">
                    <rect class="bm-bg" x="1.5" y="1.5" width="45" height="45" rx="12" />
                    <path class="bm-line" d="M11 24l9-9 7 7 7-7 5 5-12 12-7-7-5 5z" />
                    <path class="bm-spark" d="M24 28l5 5" />
                </svg>
                <span class="brand__name">ResQ<span>Hub</span></span>
            </a>
            <nav class="nav" aria-label="Main">
                <a href="<%=base%>/home">Home</a>
                <a class="hub-only" href="<%=base%>/dashboard" aria-current="page">My organization</a>
                
                
            </nav>
            <div class="account"><% if(user==null){ %><a class="btn btn--ghost btn--sm" href="<%=base%>/login">Sign in</a><% }else{ %><span class="account__who"><strong><%=esc(user.getFirstname())%> <%=esc(user.getLastname())%></strong><small><%=esc(user.getRole())%></small></span><form method="post" action="<%=base%>/logout"><button class="btn btn--ghost btn--sm" type="submit">Log out</button></form><% } %></div>
        </div>
    </header>

    <main class="wrap" id="main">
        <div class="flash" id="flash" aria-live="polite"><% if("1".equals(request.getParameter("published"))){ %><p class="notice notice--ok">Need published successfully.</p><% } %></div>

        <section class="intro">
            <h1 class="intro__title" id="hub-name"><%=esc(org==null?"My organization":org.getName())%></h1>
            <p class="intro__text">Publish needs and confirm deliveries.</p>
            <div class="intro__actions">
                <a class="btn btn--loud btn--lg" href="<%=base%>/publish">Publish a need <span aria-hidden="true">+</span></a>
                
            </div>
        </section>

        <div class="stats">
            <div class="stat">
                <p class="stat__value" id="stat-needs"><%=needs.size()%></p>
                <p class="stat__label">Published needs</p>
            </div>
            <div class="stat" id="stat-pending-tile">
                <p class="stat__value" id="stat-pending">–</p>
                <p class="stat__label">Pending offers</p>
            </div>
            <div class="stat">
                <p class="stat__value" id="stat-received">–</p>
                <p class="stat__label">Confirmed receipts</p>
            </div>
        </div>

        <section class="section" aria-labelledby="hub-needs-title">
            <div class="section__head">
                <h2 id="hub-needs-title">Your organization's needs</h2>
            </div>
            <div class="rows" id="hub-needs"><% if(needs.isEmpty()){ %><div class="empty">No published needs yet.</div><% } for(Need n:needs){ %><article class="row"><div class="row__main"><div class="tags"><span class="tag"><%=esc(n.getCategory())%></span></div><h3 class="row__title"><%=esc(n.getTitle())%></h3><p class="row__sub"><%=esc(n.getDescription())%></p><p class="row__meta"><%=esc(n.getDeliveryLocation())%></p></div><div class="row__side"><strong class="row__qty"><%=n.getRequiredQuantity()%><small><%=esc(n.getUnit())%> requested</small></strong></div></article><% } %></div>
        </section>
    </main>

    <footer class="footer">
        <div class="footer__inner">
            <p class="footer__brand">
                <svg class="footer__mark" viewBox="0 0 48 48" aria-hidden="true">
                    <rect class="bm-bg" x="1.5" y="1.5" width="45" height="45" rx="12" />
                    <path class="bm-line" d="M11 24l9-9 7 7 7-7 5 5-12 12-7-7-5 5z" />
                    <path class="bm-spark" d="M24 28l5 5" />
                </svg>
                <span class="brand__name">ResQ<span>Hub</span></span>
            </p>
            <p class="footer__text">Connecting local organizations with people who can help.</p>
            <p class="footer__copy">&copy; 2026</p>
        </div>
    </footer>
</body>

</html>
