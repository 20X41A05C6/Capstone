package com.examples.EmployeeList;

import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

public class App {

    public static void main(String[] args) {

        ApplicationContext context =
                new AnnotationConfigApplicationContext(MyConfig.class);

        EmployeeDaoImpl dao =
                context.getBean(EmployeeDaoImpl.class);

        
        // DISPLAY BEFORE UPDATE
        System.out.println("Before Update");
        dao.getAllEmployees();


        // UPDATE
        dao.updateEmployee(75000, 101);


        // DISPLAY AFTER UPDATE
        System.out.println("After Update");
        dao.getAllEmployees();


        // DELETE
        dao.deleteEmployee(102);


        // DISPLAY AFTER DELETE
        System.out.println("After Delete");
        dao.getAllEmployees();
    }
}