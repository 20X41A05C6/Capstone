<%@ page import="java.sql.*" %>
<%@ page contentType="text/html;charset=UTF-8" %>

<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Employees</title>

<style>
    body {
        font-family: Arial;
    }

    .container {
        display: flex;
        flex-wrap: wrap;
        justify-content: center;
        gap: 20px;
    }

    .card {
        width: 220px;
        border: 1px solid #ccc;
        border-radius: 10px;
        text-align: center;
        padding: 15px;
        box-shadow: 2px 2px 10px #ccc;
    }

    .card img {
        width: 100px;
        height: 100px;
        border-radius: 50%;
    }

    .name {
        font-size: 18px;
        font-weight: bold;
        margin-top: 10px;
    }

    .designation {
        color: gray;
    }

    .dept {
        margin-top: 5px;
        font-size: 14px;
    }
</style>

</head>
<body>

<h2 style="text-align:center;">Employee Profiles</h2>

<div class="container">

<%
Connection con = null;
Statement stmt = null;
ResultSet rs = null;

try {
    Class.forName("com.mysql.cj.jdbc.Driver");

    con = DriverManager.getConnection(
        "jdbc:mysql://localhost:3306/mydb", "root", "password");

    stmt = con.createStatement();
    rs = stmt.executeQuery("SELECT * FROM employees");

    while (rs.next()) {
%>

<div class="card">
    <img src="<%= rs.getString("image") %>" />
    
    <div class="name"><%= rs.getString("name") %></div>
    
    <div class="designation"><%= rs.getString("designation") %></div>
    
    <div class="dept"><%= rs.getString("dept") %></div>
</div>

<%
    }
} catch (Exception e) {
%>

<p style="color:red; text-align:center;">Error: <%= e.getMessage() %></p>

<%
} finally {
    try {
        if (rs != null) rs.close();
        if (stmt != null) stmt.close();
        if (con != null) con.close();
    } catch (Exception e) {}
}
%>

</div>

</body>
</html>