<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!doctype html><html lang="en"><head><meta charset="utf-8"><title>Log in | ResQHub</title><link rel="stylesheet" href="<%=request.getContextPath()%>/resqhub/css/styles.css"></head><body>
<main class="wrap"><h1>Log in to ResQHub</h1>
<% if(request.getAttribute("error")!=null){ %><p role="alert">Invalid username or password.</p><% } %>
<form method="post" action="<%=request.getContextPath()%>/resqhub/login">
<label>Username <input class="input" name="username" required autocomplete="username"></label>
<label>Password <input class="input" type="password" name="password" required autocomplete="current-password"></label>
<button class="btn btn--loud" type="submit">Log in</button></form>
<a href="<%=request.getContextPath()%>/resqhub/home">Home</a></main></body></html>
