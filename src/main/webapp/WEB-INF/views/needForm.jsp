<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.Map,resqhub.models.*" %>
<%! private String esc(Object o){return o==null?"":o.toString().replace("&","&amp;").replace("<","&lt;").replace(">","&gt;").replace("\"","&quot;").replace("'","&#39;");} %>
<% String base=request.getContextPath()+"/resqhub"; User user=(User)session.getAttribute("authenticated_user"); Organization org=(Organization)request.getAttribute("organization"); Map<Integer,String> events=(Map<Integer,String>)request.getAttribute("events"); %>
<!doctype html>
<html lang="en">

<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Publish a need | ResQHub</title>
    <meta name="description" content="Publish or edit a relief need for a disaster event.">
    <link rel="icon" type="image/svg+xml" href="<%=base%>/icons/favicon.svg">
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700;800&display=swap">
    <link rel="stylesheet" href="<%=base%>/css/styles.css">
    <script src="<%=base%>/js/slot-picker.js" defer></script>
    <script src="<%=base%>/js/publish-form.js" defer></script>
</head>

<body data-role="hub">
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
            <div class="account">
                <span class="account__who"><strong><%=esc(org==null?user.getUsername():org.getName())%></strong><small>Organization Representative</small></span>
                <form method="post" action="<%=base%>/logout"><button class="btn btn--ghost btn--sm" type="submit">Log out</button></form>
            </div>
        </div>
    </header>

    <main class="wrap" id="main">
        <div class="flash" id="flash" aria-live="polite"></div>

        <section class="intro">
            <a class="back" href="<%=base%>/dashboard"><span aria-hidden="true">←</span> Back to my organization</a>
            <h1 class="intro__title" id="form-title">Publish a relief need</h1>
        </section>

        <section class="<%=request.getAttribute("publishedNeed")==null?"panel panel--form":"publish-confirmation"%>" id="need-panel" aria-labelledby="form-title">
            <form <%=request.getAttribute("publishedNeed")!=null?"hidden":""%> class="form" id="need-form" method="post" action="<%=base%>/publish">
                <div class="formgrid">
                    <div class="field">
                        <label class="field__label" for="eventId">Disaster event</label>
                        <select class="input select" id="eventId" name="disaster" required><option value="">Select disaster</option><% for(Map.Entry<Integer,String> e:events.entrySet()){ %><option value="<%=e.getKey()%>" <%=String.valueOf(e.getKey()).equals(request.getParameter("disaster"))?"selected":""%>><%=esc(e.getValue())%></option><% } %></select>
                    </div>
                    <div class="field">
                        <label class="field__label" for="category">Category</label>
                        <select class="input select" id="category" name="category">
                            <option value="GOODS" <%= "GOODS".equals(request.getParameter("category"))?"selected":"" %>>Goods</option>
                            <option value="VOLUNTEERS" <%= "VOLUNTEERS".equals(request.getParameter("category"))?"selected":"" %>>Volunteers</option>
                        </select>
                    </div>
                    <div class="field wide">
                        <label class="field__label" for="title">Need title</label>
                        <input class="input" id="title" name="title" value="<%=esc(request.getParameter("title"))%>" required maxlength="80" placeholder="e.g. Blankets">
                    </div>
                    <div class="field">
                        <label class="field__label" for="quantity">Required quantity</label>
                        <input class="input" id="quantity" name="quantity" value="<%=esc(request.getParameter("quantity"))%>" type="number" min="1" max="100000" step="1" required aria-describedby="quantity-hint">
                        <p class="field__hint" id="quantity-hint" hidden></p>
                    </div>
                    <div class="field">
                        <label class="field__label" for="unit">Unit</label>
                        <input class="input" id="unit" name="unit" value="<%=esc(request.getParameter("unit"))%>" required maxlength="30" placeholder="items, cases, people">
                    </div>
                    <div class="field wide">
                        <label class="field__label" for="deliveryAddress">Delivery / meeting point</label>
                        <input class="input" id="deliveryAddress" name="location" value="<%=esc(request.getParameter("location")!=null?request.getParameter("location"):org==null?"":org.getAddress())%>" required maxlength="250" placeholder="Street, number, city">
                    </div>
                    <div class="field wide">
                        <span class="field__label" id="slots-label">Available delivery times</span>
                        <div id="slot-picker" role="group" aria-labelledby="slots-label"></div>
                    </div>
                    <div class="field wide">
                        <label class="field__label" for="notes">Notes</label>
                        <textarea class="input" id="notes" name="description" rows="2" maxlength="300" placeholder="Condition, sizes, additional information"><%=esc(request.getParameter("description"))%></textarea>
                    </div>
                </div>
                <div class="form-message" id="form-message" aria-live="polite"><%=esc(request.getAttribute("error"))%></div>
                <% if(request.getParameterValues("slot")!=null)for(String slot:request.getParameterValues("slot")){ %><input type="hidden" name="slot" value="<%=esc(slot)%>"><% } %>
                <div class="actions">
                    <button class="btn btn--loud btn--lg" type="submit" id="submit-need">Publish need</button>
                    <a class="btn btn--ghost btn--lg" href="<%=base%>/dashboard">Cancel</a>
                </div>
            </form>

            <div class="form-done" id="need-saved" <%=request.getAttribute("publishedNeed")==null?"hidden":""%>>
                <div class="form-done__box" id="need-saved-box" role="status" tabindex="-1" aria-labelledby="need-saved-title">
                    <h2 class="form-done__title" id="need-saved-title">Need published</h2>
                    <p class="form-done__text" id="need-saved-text"><%=esc(request.getAttribute("publishedNeed"))%></p>
                    <div class="form-done__actions" id="need-saved-actions"><a class="btn btn--loud btn--lg" href="<%=base%>/publish">Publish another</a><a class="btn btn--ghost btn--lg" href="<%=base%>/home">View on Home</a></div>
                </div>
            </div>
        </section>

        <section class="section" id="not-found" hidden>
            <div class="empty">
                <p class="empty__title">Not authorized.</p>
                <p>This need does not exist or belongs to another organization.</p>
                <a class="btn" href="<%=base%>/dashboard">Back to my organization</a>
            </div>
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
