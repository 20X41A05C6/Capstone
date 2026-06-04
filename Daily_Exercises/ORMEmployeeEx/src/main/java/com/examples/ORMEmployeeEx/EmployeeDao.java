package com.examples.ORMEmployeeEx;

import java.util.List;

public interface EmployeeDao {

    void insertEmployee(Employee emp);

    Employee searchEmployee(int empId);

    void updateSalary(int empId, double salary);

    void deleteEmployee(int empId);

    List<Employee> displayAllEmployees();
}

