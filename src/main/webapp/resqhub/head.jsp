<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>

<% request.setAttribute("root", request.getContextPath() + "/resqhub"); %>
<% request.setAttribute("v", resqhub.controllers.Html.VERSION); %>

<meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<link rel="icon" type="image/svg+xml" href="${root}/icons/favicon.svg">
<link rel="preconnect" href="https://fonts.googleapis.com">
<link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
<link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700;800&display=swap">
<link rel="stylesheet" href="${root}/css/styles.css?v=${v}">
<script src="${root}/js/ui.js?v=${v}" defer></script>

