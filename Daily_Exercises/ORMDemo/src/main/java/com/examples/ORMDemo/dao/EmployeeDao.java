package com.examples.ORMDemo.dao;

import java.util.List;

import com.examples.ORMDemo.entity.Employee;

public interface EmployeeDao {

    void saveEmployee(Employee obj);

    Employee getEmployee(int id);

    List<Employee> getAllEmployees();

    void updateSalary(int id, double salary);

    void deleteEmployee(int id);

    List<Employee> fetchEmployeeSalary(double salary);

    List<Employee> fetchEmployeeByName(String ch);

    Long fetchEmployeeTotal();

    Double maxEmployeeSalary();

	List<Employee> betweenSalary(double minSalary, double maxSalary);

	List<Employee> equalSalary(double equalSalary);

	List<Employee> lessThanSalary(double lessSalary);

	List<Employee> sortEmployees();

	Double minSalary();

	Double totalSalary();

	Double avgSalary();

	List<Employee> getEmployeesUsingOr();
}