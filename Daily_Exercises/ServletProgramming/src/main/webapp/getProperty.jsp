<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Insert title here</title>
</head>
<body>

<jsp:useBean id="user" class="examples.User" scope="request" />

<h2>User Name:</h2>

<jsp:getProperty name="user" property="username" />

</body>
</html>