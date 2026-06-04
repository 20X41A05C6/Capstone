package com.examples.ORMEmployeeEx;

import java.util.List;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@Transactional
public class EmployeeDaoImpl implements EmployeeDao {

    @Autowired
    private SessionFactory sessionFactory;

    @Override
    public void insertEmployee(Employee emp) {

        Session session =
                sessionFactory.getCurrentSession();

        session.save(emp);
    }

    @Override
    public Employee searchEmployee(int empId) {

        Session session =
                sessionFactory.getCurrentSession();

        return session.get(Employee.class, empId);
    }

    @Override
    public void updateSalary(int empId, double salary) {

        Session session =
                sessionFactory.getCurrentSession();

        Employee emp =
                session.get(Employee.class, empId);

        if(emp != null) {

            emp.setEmpSalary(salary);

            session.update(emp);
        }
    }

    @Override
    public void deleteEmployee(int empId) {

        Session session =
                sessionFactory.getCurrentSession();

        Employee emp =
                session.get(Employee.class, empId);

        if(emp != null) {

            session.delete(emp);
        }
    }

    @Override
    public List<Employee> displayAllEmployees() {

        Session session =
                sessionFactory.getCurrentSession();

        return session.createQuery(
                "from Employee",
                Employee.class)
                .getResultList();
    }
}