package com.examples.StudentList;

import java.util.List;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.query.NativeQuery;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

@Repository
public class StudentDaoImpl implements StudentDao {

    @Autowired
    private SessionFactory sessionFactory;


    // INSERT
    @Override
    public void insertStudent(Student student) {

        Session session = sessionFactory.openSession();

        Transaction tx = session.beginTransaction();

        session.save(student);

        tx.commit();

        session.close();

        System.out.println("Student Inserted Successfully");
    }


    // DISPLAY
    @Override
    public void getAllStudents() {

        Session session = sessionFactory.openSession();

        String sql = "SELECT * FROM student";

        List<Student> list =
                session.createNativeQuery(sql, Student.class).list();

        for (Student s : list) {

            System.out.println(
                    s.getId() + " " +
                    s.getName() + " " +
                    s.getMarks()
            );
        }

        session.close();
    }


    // UPDATE
    @Override
    public void updateStudent(double marks, int id) {

        Session session = sessionFactory.openSession();

        Transaction tx = session.beginTransaction();

        String sql =
                "UPDATE student SET marks = :marks WHERE id = :id";

        NativeQuery<?> query =
                session.createNativeQuery(sql);

        query.setParameter("marks", marks);

        query.setParameter("id", id);

        int rows = query.executeUpdate();

        tx.commit();

        session.close();

        System.out.println("Updated " + rows + " row(s)");
    }


    // DELETE
    @Override
    public void deleteStudent(int id) {

        Session session = sessionFactory.openSession();

        Transaction tx = session.beginTransaction();

        String sql =
                "DELETE FROM student WHERE id = :id";

        NativeQuery<?> query =
                session.createNativeQuery(sql);

        query.setParameter("id", id);

        int rows = query.executeUpdate();

        tx.commit();

        session.close();

        System.out.println("Deleted " + rows + " row(s)");
    }
}