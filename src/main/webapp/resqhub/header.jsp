<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!-- navigation bar --->

    <header class="topbar">
        <div class="topbar__inner">
            <a class="brand" href="index.jsp" aria-label="ResQHub home">
                <svg class="brand__mark" viewBox="0 0 48 48" aria-hidden="true">
                    <rect class="bm-bg" x="1.5" y="1.5" width="45" height="45" rx="12" />
                    <path class="bm-line" d="M11 24l9-9 7 7 7-7 5 5-12 12-7-7-5 5z" />
                    <path class="bm-spark" d="M24 28l5 5" />
                </svg>
                <span class="brand__name">ResQ<span>Hub</span></span>
            </a>
            <nav class="nav" aria-label="Main">
                <a href="index.jsp" ${param.active == 'home' ? 'aria-current="page"' : ''}>Home</a>
                <a class="hub-only" href="dashboard.jsp" ${param.active == 'dashboard' ? 'aria-current="page"' : ''}>My organization</a>
                <a class="hub-only" href="offers.jsp" ${param.active == 'offers' ? 'aria-current="page"' : ''}>Incoming offers <span class="count" data-pending-count hidden></span></a>
                <a href="disasters.jsp" ${param.active == 'disasters' ? 'aria-current="page"' : ''}>Disasters</a>
            </nav>
            <div class="account">
                <span class="account__who"><strong data-account-name></strong><small data-account-role></small></span>
                <button class="btn btn--ghost btn--sm" type="button" data-logout>Log out</button>
            </div>
        </div>
    </header>

