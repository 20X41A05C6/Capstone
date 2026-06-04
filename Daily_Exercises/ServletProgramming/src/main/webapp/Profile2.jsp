<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>webpage</title>
</head>
<body>


<%
    String name = (String) session.getAttribute("username");
%>

<p>Welcome to my webpage <%= name %></p>

</body>
</html>