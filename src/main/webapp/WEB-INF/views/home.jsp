<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.*,resqhub.models.*" %>
<%! private String esc(Object o){return o==null?"":o.toString().replace("&","&amp;").replace("<","&lt;").replace(">","&gt;").replace("\"","&quot;").replace("'","&#39;");} %>
<% String base=request.getContextPath()+"/resqhub"; User user=(User)session.getAttribute("authenticated_user"); boolean hub=user!=null && "organization representative".equals(user.getRole()); List<Need> needs=(List<Need>)request.getAttribute("needs"); %>
<% List<Organization> orgs=(List<Organization>)request.getAttribute("organizations"); Map<Integer,String> names=new HashMap<Integer,String>(); for(Organization o:orgs)names.put(o.getId(),o.getName()); Map<Integer,String> events=(Map<Integer,String>)request.getAttribute("events"); Map<Integer,String> types=(Map<Integer,String>)request.getAttribute("types"); Map<Integer,String> kinds=(Map<Integer,String>)request.getAttribute("kinds"); %>
<!doctype html>
<html lang="en">

<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>ResQHub | Every need matters</title>
    <meta name="description" content="Find relief needs published by local organizations and pledge what you can give.">
    <link rel="icon" type="image/svg+xml" href="<%=base%>/icons/favicon.svg">
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700;800&display=swap">
    <link rel="stylesheet" href="<%=base%>/css/styles.css">
<script src="<%=base%>/js/home-filters.js" defer></script>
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
                <a href="<%=base%>/home" aria-current="page">Home</a>
                <a class="hub-only" href="<%=base%>/dashboard">My organization</a>
                
                
            </nav>
            <div class="account"><% if(user==null){ %><a class="btn btn--ghost btn--sm" href="<%=base%>/login">Sign in</a><% }else{ %><span class="account__who"><strong><%=esc(user.getFirstname())%> <%=esc(user.getLastname())%></strong><small><%=esc(user.getRole())%></small></span><form method="post" action="<%=base%>/logout"><button class="btn btn--ghost btn--sm" type="submit">Log out</button></form><% } %></div>
        </div>
    </header>

    <main class="wrap" id="main">
        <div class="flash" id="flash" aria-live="polite"></div>

        <section class="hero" aria-labelledby="hero-title">
            <span class="hero__media" aria-hidden="true"></span>
            <div class="hero__content">
                <h1 id="hero-title">Every need<br>matters</h1>
                <p class="lede citizen-only">Find a specific request from a local organization and pledge exactly what you can give.</p>
                <p class="lede hub-only">Publish what your organization needs and follow every pledge until it arrives.</p>
                <div class="actions hub-only">
                    <a class="btn btn--loud btn--lg" href="<%=base%>/publish">Publish a need <span aria-hidden="true">+</span></a>
                </div>
            </div>
            <dl class="hero__stats">
                <div><dt>Published needs</dt><dd id="stat-needs"><%=needs.size()%></dd></div>
                <div><dt>Disaster events</dt><dd id="stat-events"><%=events.size()%></dd></div>
                <div><dt>Organizations</dt><dd id="stat-hubs"><%=orgs.size()%></dd></div>
            </dl>
        </section>

        <section class="section" id="needs" aria-labelledby="needs-title">
            <div class="section__head">
                <div>
                    <h2 id="needs-title">Relief needs <span class="pill-num" id="open-count" title="Published needs"><%=needs.size()%></span></h2>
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
                        <option value="All">All disasters</option><% for(Map.Entry<Integer,String> e:events.entrySet()){ %><option value="<%=e.getKey()%>"><%=esc(e.getValue())%></option><% } %>
                    </select>
                </div>
            </form>

            <p class="results-count" id="result-count" aria-live="polite"></p>
            <div class="cards" id="results"><% for(Need n:needs){ %><article class="card on-photo" data-category="<%=esc(n.getCategory())%>" data-event="<%=n.getDisasterId()%>"><span class="photo photo--<%=esc(kinds.get(n.getDisasterId()))%>" aria-hidden="true"></span><div class="card__top"><span class="chip"><%=esc(types.get(n.getDisasterId()))%></span></div><div class="card__body"><div class="tags"><span class="tag"><%=esc(n.getCategory())%></span></div><h3 class="card__title"><%=esc(n.getTitle())%></h3><p class="card__sub"><%=esc(names.get(n.getOrgId()))%><br><%=esc(events.get(n.getDisasterId()))%></p><div class="qty"><strong><%=java.math.BigDecimal.valueOf(n.getRequiredQuantity()).stripTrailingZeros().toPlainString()%><small><%=esc(n.getUnit())%></small></strong></div><p class="card__meta">Requested quantity · <%=esc(n.getDeliveryLocation())%></p></div></article><% } %></div><div class="empty" id="no-results" hidden>No matching needs.</div>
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
