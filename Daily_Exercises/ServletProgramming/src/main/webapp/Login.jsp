<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>

<html>
<body>

<form action="Login" method="POST">
    
    First Name: <input type="text" name="username">
    <br />

    Password: <input type="text" name="password" />
    <br />

    <input type="submit" value="Submit" />

</form>

<!-- 🔴 Error Message -->
<p style="color:red;">
    ${errorMsg}
</p>

<a href="Signup.html">signup</a>

</body>
</html>