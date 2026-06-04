<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8" %>

<%@ page import="examples.UserDetails" %>
<%@ page import="javax.servlet.RequestDispatcher" %>

<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Process</title>
</head>
<body>

<%
String username = request.getParameter("username");
String phone = request.getParameter("phone");

try {

    if (phone == null || phone.length() < 10) {
        throw new Exception("Phone number must be at least 10 digits");
    }

   
    request.setAttribute("username", username);
    request.setAttribute("phone", phone);

    RequestDispatcher rd = request.getRequestDispatcher("success.jsp");
    rd.forward(request, response);

} catch (Exception e) {

    request.setAttribute("error", e.getMessage());
    RequestDispatcher rd = request.getRequestDispatcher("errorPage.jsp");
    rd.forward(request, response);
}
%>
</body>
</html>