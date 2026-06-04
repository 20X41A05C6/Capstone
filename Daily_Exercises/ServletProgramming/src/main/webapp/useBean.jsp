<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>user been ex</title>
</head>
<body>

<jsp:useBean id="user" class="examples.User" scope="request" />

<jsp:setProperty name="user" property="username" param="username" />

<h2>User Name:</h2>

<jsp:getProperty name="user" property="username" />

</body>
</html>