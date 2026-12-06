<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.Map" %>
<%! private String esc(Object o){return o==null?"":o.toString().replace("&","&amp;").replace("<","&lt;").replace(">","&gt;").replace("\"","&quot;").replace("'","&#39;");} %>
<!doctype html><html lang="en"><head><meta charset="utf-8"><title>Publish a need | ResQHub</title><link rel="stylesheet" href="<%=request.getContextPath()%>/resqhub/css/styles.css"></head><body><main class="wrap">
<a href="<%=request.getContextPath()%>/resqhub/dashboard">Back to dashboard</a><h1>Publish a need</h1>
<% if(request.getAttribute("error")!=null){ %><p role="alert"><%=esc(request.getAttribute("error"))%></p><% } %>
<form method="post" action="<%=request.getContextPath()%>/resqhub/publish">
<div class="field"><label>Disaster <select class="input" name="disaster" required><option value="">Select disaster</option>
<% for(Map.Entry<Integer,String> e:((Map<Integer,String>)request.getAttribute("events")).entrySet()){ %><option value="<%=e.getKey()%>"><%=esc(e.getValue())%></option><% } %></select></label></div>
<div class="field"><label>Category <select class="input" name="category"><option value="GOODS">Goods</option><option value="VOLUNTEERS">Volunteers</option></select></label></div>
<div class="field"><label>Title <input class="input" name="title" maxlength="150" required></label></div>
<div class="field"><label>Quantity <input class="input" type="number" name="quantity" min="0.01" step="0.01" max="99999999.99" required></label></div>
<div class="field"><label>Unit <input class="input" name="unit" maxlength="100" required></label></div>
<div class="field"><label>Delivery location <input class="input" name="location" maxlength="250" required></label></div>
<div class="field"><label>Notes <textarea class="input" name="description"></textarea></label></div>
<div class="field"><label>Delivery date and time <input class="input" type="datetime-local" name="slot" required></label></div>
<div class="field"><label>Additional delivery time <input class="input" type="datetime-local" name="slot"></label></div>
<div class="field"><label>Additional delivery time <input class="input" type="datetime-local" name="slot"></label></div>
<button class="btn btn--loud" type="submit">Publish need</button></form></main></body></html>
