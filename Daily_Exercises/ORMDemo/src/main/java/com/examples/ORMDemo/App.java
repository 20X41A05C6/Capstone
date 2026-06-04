package com.examples.ORMDemo;


import java.util.List;
import java.util.Scanner;

import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import com.examples.ORMDemo.dao.EmployeeDao;
import com.examples.ORMDemo.dao.EmployeeDaoImpl;
import com.examples.ORMDemo.entity.Employee;

public class App {

    public static void main(String[] args) {

        ApplicationContext context =new AnnotationConfigApplicationContext(MyConfig.class);
        
        EmployeeDaoImpl EmpDao =context.getBean(EmployeeDaoImpl.class);
        
        EmpDao.getAllEmployees();
        
//      StudentDao studentDao =context.getBean(StudentDao.class);
//
//      Scanner s = new Scanner(System.in);
//
//		System.out.println(
//      				"Enter rollno name email");
//        
//        int rollno = s.nextInt();
//        String name = s.next();
//        String email = s.next();
//
//        Student obj = new Student();
//
//        obj.setRollno(rollno);
//        obj.setName(name);
//        obj.setEmail(email);
        
//        studentDao.saveStudent(obj);
//
//        Student data =
//                studentDao.getStudent(rollno);
//
//        System.out.println(
//                data.getName() + " -- " +
//                data.getEmail());
//        
//        
//        
//        System.out.println("Enter rollno to delete");
//
//        int rollno1 = s.nextInt();
//
//        // delete operation
//        studentDao.deleteStudent(rollno1);
//
//        System.out.println("Student deleted successfully");

        
        
//        EmployeeDao employeeDao =context.getBean(EmployeeDao.class);

//        Scanner s = new Scanner(System.in);
//        while(true) {
//
//            System.out.println("\n===== EMPLOYEE MENU =====");
//
//            System.out.println("1. Insert Employee");
//            System.out.println("2. Search Employee");
//            System.out.println("3. Display All Employees");
//            System.out.println("4. Update Salary");
//            System.out.println("5. Delete Employee");
//            System.out.println("6. Employees Greater Than Salary");
//            System.out.println("7. Employee Name Starts With");
//            System.out.println("8. Total Employees");
//            System.out.println("9. Max Salary");
//            System.out.println("11. Employees Less Than Salary");
//            System.out.println("12. Employees Equal Salary");
//            System.out.println("13. Employees Salary Between");
//            System.out.println("15. Sort Employees");
//            System.out.println("16. Min Salary");
//            System.out.println("17. Total Salary");
//            System.out.println("18. Average Salary");
//            System.out.println("19. Employees Using OR");
//            System.out.println("20. Exit");
//
//            System.out.println("Enter Choice");
//
//            int choice = s.nextInt();
//
//            switch(choice) {
//
//            case 1:
//
//                Employee emp = new Employee();
//
//                System.out.println("Enter ID Name Department Salary Email");
//
//                emp.setEmpId(s.nextInt());
//                emp.setEmpName(s.next());
//                emp.setEmpDepartment(s.next());
//                emp.setEmpSalary(s.nextDouble());
//                emp.setEmpEmail(s.next());
//
//                employeeDao.saveEmployee(emp);
//
//                System.out.println("Employee Inserted");
//
//                break;
//
//            case 2:
//
//                System.out.println("Enter Employee ID");
//
//                int id = s.nextInt();
//
//                Employee e =employeeDao.getEmployee(id);
//
//                System.out.println(e);
//
//                break;
//
//
//            case 3:
//
//                List<Employee> list =employeeDao.getAllEmployees();
//
//                for(Employee obj : list) {
//
//                    System.out.println(obj);
//                }
//
//                break;
//
//
//            case 4:
//
//                System.out.println("Enter Employee ID");
//
//                int empId = s.nextInt();
//
//                System.out.println("Enter New Salary");
//
//                double salary = s.nextDouble();
//
//                employeeDao.updateSalary(empId, salary);
//
//                System.out.println("Salary Updated");
//
//                break;
//
//
//            case 5:
//
//                System.out.println("Enter Employee ID");
//
//                int deleteId = s.nextInt();
//
//                employeeDao.deleteEmployee(deleteId);
//
//                System.out.println("Employee Deleted");
//
//                break;
//
//
//            case 6:
//
//                System.out.println("Enter Salary..");
//
//                double sal = s.nextDouble();
//
//                List<Employee> salaryList = employeeDao.fetchEmployeeSalary(sal);
//
//                for(Employee obj : salaryList) {
//
//                    System.out.println(obj);
//                }
//
//                break;
//
//
//            case 7:
//
//                System.out.println("Enter Starting Letter");
//                String ch = s.next();
//                List<Employee> nameList = employeeDao.fetchEmployeeByName(ch);
//                for(Employee obj : nameList) {
//
//                    System.out.println(obj);
//                }
//
//                break;
//
//
//            case 8:
//
//                Long total = employeeDao.fetchEmployeeTotal();
//
//                System.out.println("Total Employees = " + total);
//
//                break;
//
//
//            case 9:
//
//                Double max = employeeDao.maxEmployeeSalary();
//
//                System.out.println( "Maximum Salary = " + max);
//
//                break;
//
//            case 11:
//
//                System.out.println("Enter Salary");
//                double lessSalary =s.nextDouble();
//                List<Employee> lessList =employeeDao.lessThanSalary(lessSalary);
//
//                for(Employee obj : lessList) {
//
//                    System.out.println(obj);
//                }
//
//                break;
//
//
//            case 12:
//                System.out.println("Enter Salary");
//
//                double equalSalary =s.nextDouble();
//
//                List<Employee> equalList =employeeDao.equalSalary(equalSalary);
//                for(Employee obj : equalList) {
//
//                    System.out.println(obj);
//                }
//
//                break;
//
//            case 13:
//                System.out.println( "Enter Min Salary");
//                double minSalary = s.nextDouble();
//
//                System.out.println( "Enter Max Salary");
//
//                double maxSalary = s.nextDouble();
//
//                List<Employee> betweenList = employeeDao.betweenSalary( minSalary, maxSalary);
//                for(Employee obj : betweenList) {
//
//                    System.out.println(obj);
//                }
//
//                break;
//                
//            case 14:
//                List<Employee> sortList = employeeDao.sortEmployees();
//
//                for(Employee obj : sortList) {
//                    System.out.println(obj);
//                }
//
//                break;
//                
//            case 16:
//                System.out.println( employeeDao.minSalary()
//                );
//
//                break;    
//                
//            case 17:
//
//                System.out.println( employeeDao.totalSalary()
//                );
//
//                break;
//                
//            case 18:
//
//                System.out.println( employeeDao.avgSalary()
//                );
//
//                break;
//                
//            case 19:
//
//                List<Employee> orList =employeeDao.getEmployeesUsingOr();
//                for(Employee obj : orList) {
//
//                    System.out.println(obj);
//                }
//
//                break;
//            case 20:
//                System.exit(0);
//
//
//            default:
//
//                System.out.println("Invalid Choice");
//            }
//        }
        
        
    }
}




