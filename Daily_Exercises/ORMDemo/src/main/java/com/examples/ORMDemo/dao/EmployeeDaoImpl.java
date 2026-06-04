//package com.examples.ORMDemo.dao;
//
//import java.util.List;
//
//import org.hibernate.Criteria;
//import org.hibernate.Session;
//import org.hibernate.SessionFactory;
//import org.hibernate.criterion.Order;
//
//import org.hibernate.criterion.Projections;
//import org.hibernate.criterion.Restrictions;
//
//import org.hibernate.criterion.Criterion;
//import org.hibernate.criterion.LogicalExpression;
//
//
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Repository;
//import org.springframework.transaction.annotation.Transactional;
//
//import com.examples.ORMDemo.entity.Employee;
//
//@Repository
//@Transactional
//public class EmployeeDaoImpl implements EmployeeDao {
//
//    @Autowired
//    private SessionFactory sessionFactory;
//    
//    public void getAllEmployees() {
//    	Session 
//    }
//    


//    @Override
//    public void saveEmployee(Employee obj) {
//        Session session =sessionFactory.getCurrentSession();
//        session.save(obj);
//    }
//
//
//    @Override
//    public Employee getEmployee(int id) {
//        Session session = sessionFactory.getCurrentSession();
//        return session.get(Employee.class, id);
//    }
//
//
//    @Override
//    public List<Employee> getAllEmployees() {
//
//        Session session = sessionFactory.getCurrentSession();
//        Criteria cr = session.createCriteria(Employee.class);
//        return cr.list();
//    }
//
//
//    @Override
//    public void updateSalary(int id, double salary) {
//
//        Session session =sessionFactory.getCurrentSession();
//
//        Employee emp =session.get(Employee.class, id);
//
//        if(emp != null) {
//            emp.setEmpSalary(salary);
//            session.update(emp);
//        }
//    }
//
//
//    @Override
//    public void deleteEmployee(int id) {
//
//        Session session = sessionFactory.getCurrentSession();
//        Employee emp =session.get(Employee.class, id);
//        if(emp != null) {
//            session.delete(emp);
//        }
//    }
//
//
//    @Override
//    public List<Employee> fetchEmployeeSalary(double salary) {
//        Session session =sessionFactory.getCurrentSession();
//        Criteria cr =session.createCriteria(Employee.class);
//        cr.add(Restrictions.gt("empSalary",salary));
//        return cr.list();
//    }
//
//
//    public List<Employee> lessThanSalary(double salary) {
//        Session session =sessionFactory.getCurrentSession();
//        Criteria cr =session.createCriteria(Employee.class);
//        cr.add(Restrictions.lt("empSalary",salary));
//        return cr.list();
//    }
//
//    public List<Employee> equalSalary(double salary) {
//
//        Session session =sessionFactory.getCurrentSession();
//
//        Criteria cr =session.createCriteria(Employee.class);
//        cr.add(Restrictions.eq("empSalary",salary));
//        return cr.list();
//    }
//
//    public List<Employee> betweenSalary( double min,double max) {
//
//        Session session = sessionFactory.getCurrentSession();
//        Criteria cr = session.createCriteria(Employee.class);
//        cr.add(Restrictions.between("empSalary",min,max));
//        return cr.list();
//    }
//
//    @Override
//    public List<Employee> fetchEmployeeByName(String ch) {
//        Session session =sessionFactory.getCurrentSession();
//        Criteria cr =session.createCriteria(Employee.class);
//        
//        cr.add(Restrictions.ilike( "empName", ch + "%" ) );
//        return cr.list();
//    }
//
//    @Override
//    public Long fetchEmployeeTotal() {
//        Session session =sessionFactory.getCurrentSession();
//        String hql ="select count(empId) from Employee";
//        return (Long) session
//                .createQuery(hql)
//                .uniqueResult();
//    }
//
//    @Override
//    public Double maxEmployeeSalary() {
//        Session session =sessionFactory.getCurrentSession();
//        String hql ="select max(empSalary) from Employee";
//        return (Double) session
//                .createQuery(hql)
//                .uniqueResult();
//    }
//    
//    @Override
//    public List<Employee> sortEmployees() {
//        Session session =sessionFactory.getCurrentSession();
//        Criteria cr = session.createCriteria(Employee.class);
//        // sorting salary descending
//        cr.addOrder(Order.desc("empSalary"));
//        return cr.list();
//    }
//
//    @Override
//    public Double minSalary() {
//
//        Session session = sessionFactory.getCurrentSession();
//
//        Criteria cr = session.createCriteria(Employee.class);
//        cr.setProjection( Projections.min("empSalary") );
//        return (Double) cr.uniqueResult();
//    }
//    
//    @Override
//    public Double totalSalary() {
//        Session session = sessionFactory.getCurrentSession();
//
//        Criteria cr = session.createCriteria(Employee.class);
//
//        cr.setProjection( Projections.sum("empSalary") );
//
//        return (Double) cr.uniqueResult();
//    }
//    
//    @Override
//    public Double avgSalary() {
//
//        Session session = sessionFactory.getCurrentSession();
//
//        Criteria cr = session.createCriteria(Employee.class);
//        cr.setProjection(Projections.avg("empSalary"));
//        return (Double) cr.uniqueResult();
//    }
//    
//    
//    @Override
//    public List<Employee> getEmployeesUsingOr() {
//
//        Session session = sessionFactory.getCurrentSession();
//        Criteria cr =session.createCriteria(Employee.class);
//
//        Criterion salary = Restrictions.gt(
//                    "empSalary",
//                    20000.0
//                );
//        Criterion department = Restrictions.ilike(
//                    "empDepartment",
//                    "IT"
//                );
//        
////        USING AND
//        
////        LogicalExpression orExp =Restrictions.and(
////                salary,
////                department
////            );
//        LogicalExpression orExp =Restrictions.or(
//                    salary,
//                    department
//                );
//        cr.add(orExp);
//        return cr.list();
//    }
//   
//}

package com.examples.ORMDemo.dao;

import java.util.List;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.query.NativeQuery;
import org.springframework.beans.factory.annotation.Autowired;

import com.examples.ORMDemo.entity.Employee;

public class EmployeeDaoImpl {
              
	    @Autowired
	    private SessionFactory sessionFactory;

	   

	    public void getAllEmployees() {

	        Session session = sessionFactory.openSession();

	        String sql = "SELECT * FROM employee";

	    
	        List<Employee> list = session.createNativeQuery(sql, Employee.class).list();


	        for (Employee e : list) {
	            System.out.println(e.getEmpId() + " "
	                    + e.getEmpName() + " "
	                    + e.getEmpSalary());
	        }

	        session.close();
	    }
	}