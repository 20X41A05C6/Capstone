package com.examples.EmployeeList;

public interface EmployeeDao {

    void insertEmployee(Employee emp);

    void getAllEmployees();

    void updateEmployee(double salary, int empid);

    void deleteEmployee(int empid);
}