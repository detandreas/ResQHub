<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page errorPage="error.jsp" %>
<!doctype html>
<html lang="en">
<head>
    <meta charset="utf-8">
    <title>ResQHub | Server check</title>
</head>
<body>
    <h1>ResQHub is running</h1>
    <p>This page was rendered by a JSP, with data from a servlet.</p>
    <ul>
        <li>Java: ${javaVersion}</li>
        <li>Server: ${serverInfo}</li>
        <li>MySQL: ${mysqlVersion}</li>
        <li>MySQL driver: ${driverVersion}</li>
    </ul>
</body>
</html>
