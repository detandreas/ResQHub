<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<% String base=request.getContextPath()+"/resqhub"; %>
<!doctype html>
<html lang="en">

<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Sign in | ResQHub</title>
    <meta name="description" content="Sign in to ResQHub as a contributor or as an organization representative.">
    <link rel="icon" type="image/svg+xml" href="<%=base%>/icons/favicon.svg">
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700;800&display=swap">
    <link rel="stylesheet" href="<%=base%>/css/styles.css">
</head>

<body>
    <a class="skip" href="#main">Skip to content</a>

    <header class="topbar">
        <div class="topbar__inner">
            <a class="brand" href="<%=base%>/login" aria-label="ResQHub sign in">
                <svg class="brand__mark" viewBox="0 0 48 48" aria-hidden="true">
                    <rect class="bm-bg" x="1.5" y="1.5" width="45" height="45" rx="12" />
                    <path class="bm-line" d="M11 24l9-9 7 7 7-7 5 5-12 12-7-7-5 5z" />
                    <path class="bm-spark" d="M24 28l5 5" />
                </svg>
                <span class="brand__name">ResQ<span>Hub</span></span>
            </a>
        </div>
    </header>

    <main class="wrap" id="main">
        <div class="flash" id="flash" aria-live="polite"></div>

        <div class="login">
            <section class="login__media on-photo" aria-label="About ResQHub">
                <span class="photo photo--hero" aria-hidden="true"></span>
                <div>
                    <p class="login__title">Every need<br>matters</p>
                </div>
            </section>

            <section class="panel login__panel" aria-labelledby="login-title">
                <h1 class="panel__title panel__title--lg" id="login-title">Sign in</h1>

                <form class="form" id="login-form" method="post" action="<%=base%>/login">
                    <div class="field">
                        <label class="field__label" for="username">Email or username</label>
                        <input class="input" id="username" name="username" type="text" required maxlength="120" autocomplete="username" autocapitalize="none"
                            spellcheck="false">
                    </div>
                    <div class="field">
                        <label class="field__label" for="password">Password</label>
                        <input class="input" id="password" name="password" type="password" required maxlength="64" autocomplete="current-password">
                    </div>
                    <div class="form-message" id="form-message" aria-live="polite"><% if(request.getAttribute("error")!=null){ %><p class="notice notice--error">Invalid email, username or password.</p><% } %></div>
                    <div class="actions">
                        <button class="btn btn--loud btn--lg login__submit" type="submit">Sign in <span class="arrow"
                                aria-hidden="true">→</span></button>
                    </div>
                </form>
                <div class="guest-entry"><a class="btn btn--ghost btn--lg" href="<%=base%>/home" id="guest-entry">Continue as Guest</a></div>
                
            </section>
        </div>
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
