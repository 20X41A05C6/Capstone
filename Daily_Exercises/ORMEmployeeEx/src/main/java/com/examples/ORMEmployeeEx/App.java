package com.examples.ORMEmployeeEx;

import java.util.List;
import java.util.Scanner;

import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

public class App {

    public static void main(String[] args) {

        ApplicationContext context =new AnnotationConfigApplicationContext(MyConfig.class);

        EmployeeDao dao =context.getBean(EmployeeDao.class);

        Scanner s = new Scanner(System.in);

        // INSERT
        System.out.println("Enter Employee Details");

        Employee emp = new Employee();

        System.out.println("Enter ID, Name, Department, Salary, Email");

        emp.setEmpId(s.nextInt());
        emp.setEmpName(s.next());
        emp.setEmpDepartment(s.next());
        emp.setEmpSalary(s.nextDouble());
        emp.setEmpEmail(s.next());

        dao.insertEmployee(emp);

        System.out.println("Employee Inserted");

        // SEARCH
        System.out.println("Enter Employee ID to Search");

        int searchId = s.nextInt();

        Employee e =dao.searchEmployee(searchId);

        System.out.println(e);

        // UPDATE
        System.out.println("Enter Employee ID to Update Salary");

        int updateId = s.nextInt();

        System.out.println("Enter New Salary");

        double salary = s.nextDouble();

        dao.updateSalary(updateId, salary);

        System.out.println("Salary Updated");

        // DELETE
        System.out.println("Enter Employee ID to Delete");

        int deleteId = s.nextInt();

        dao.deleteEmployee(deleteId);

        System.out.println("Employee Deleted");

        
        List<Employee> list =
                dao.displayAllEmployees();

        System.out.println("All Employees");

        for(Employee obj : list) {

            System.out.println(obj);
        }
    }
}