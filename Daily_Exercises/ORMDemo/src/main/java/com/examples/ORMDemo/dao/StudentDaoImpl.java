package com.examples.ORMDemo.dao;

import java.util.List;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.examples.ORMDemo.entity.Student;

@Repository
@Transactional
public class StudentDaoImpl implements StudentDao {

    @Autowired
    private SessionFactory sessionFactory;

    @Override
    public void saveStudent(Student obj) {

        Session sobj = sessionFactory.getCurrentSession();
        sobj.save(obj);
    }

    @Override
    public Student getStudent(int rollno) {

        Session sobj = sessionFactory.getCurrentSession();

        return sobj.get(Student.class, rollno);
    }

    @Override
    public List<Student> getAll() {

        Session sobj = sessionFactory.getCurrentSession();

        return sobj.createQuery("from Student", Student.class)
                   .getResultList();
    }
    
    
    
    @Override
    public void deleteStudent(int rollno) {

        Session sobj = sessionFactory.getCurrentSession();

        Student student =
                sobj.get(Student.class, rollno);

        if(student != null) {

            sobj.delete(student);
        }
    }
}