<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page isErrorPage="true" %>
<%
// The details go to the Tomcat log, so visitors never see them
if (exception != null) {
    application.log("ResQHub error page shown", exception);
}

// Set by Tomcat when web.xml sends an error here
Integer status = (Integer) request.getAttribute("javax.servlet.error.status_code");
boolean notFound = status != null && status == 404;
String title = notFound ? "Page not found" : "Something went wrong";
String message = notFound
    ? "The page you are looking for does not exist."
    : "We could not complete your request. Please try again in a few minutes.";
%>

<!doctype html>
<html lang="en">

<head>
    <%@ include file="head.jsp" %>
    <title><%= title %> | ResQHub</title>
</head>

<body>
    <a class="skip" href="#main">Skip to content</a>

    <jsp:include page="header.jsp" />

    <main class="wrap error-page" id="main">
        <section class="intro">
            <h1 class="intro__title"><%= title %></h1>
            <p class="intro__text"><%= message %></p>
            <div class="intro__actions">
                <a class="btn btn--loud btn--lg" href="${root}/home">Back to home</a>
            </div>
        </section>
    </main>

    <%@ include file="footer.jsp" %>
</body>

</html>
