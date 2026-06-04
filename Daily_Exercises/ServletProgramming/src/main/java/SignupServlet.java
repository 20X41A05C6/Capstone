import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.util.Scanner;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;


@WebServlet("/Signup")
public class SignupServlet extends HttpServlet {

	public SignupServlet() {
		super();

	}

	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		String name = request.getParameter("username");
		String eamil = request.getParameter("email");

		String password = request.getParameter("password");

		 String URL = "jdbc:mysql://localhost:3306/employee";
	        String USER = "root";
	        String PASS = "password";
		String query = "insert into myusers values(?,?,?)";

		try {
			// Load Driver (optional in newer versions)
		
		Class.forName("com.mysql.cj.jdbc.Driver"); // step 1
			Connection connobj = DriverManager.getConnection(URL, USER, PASS); // step2
			PreparedStatement statement = connobj.prepareStatement(query);
			statement.setString(1, name);
			statement.setString(2, eamil);
			statement.setString(3, password);


			statement.executeUpdate();// executing the query
			RequestDispatcher dispatcher = getServletContext().getRequestDispatcher("/Login.jsp");
			dispatcher.forward(request, response);
			

		} catch (Exception e) {
		  response.getWriter().append("eror : "+e);
		}

	}

}