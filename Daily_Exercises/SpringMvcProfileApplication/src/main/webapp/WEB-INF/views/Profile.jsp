<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Profile Page</title>
</head>
<body>

<h1>User Profile</h1>

<img src="${imageurl}" width="150" height="150" />

<h2>Username: ${username}</h2>

<h3>Designation: ${designation}</h3>

<br>

<a href="login">Login</a>
<br>
<a href="signup">Signup</a>

</body>
</html>