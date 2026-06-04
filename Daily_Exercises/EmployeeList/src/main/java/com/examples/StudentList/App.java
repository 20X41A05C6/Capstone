package com.examples.StudentList;

import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

public class App {

    public static void main(String[] args) {

        ApplicationContext context =
                new AnnotationConfigApplicationContext(MyConfig.class);

        StudentDaoImpl dao =
                context.getBean(StudentDaoImpl.class);


        // INSERT STUDENTS
        Student s1 =
                new Student(12, "sam", 87);

        Student s2 =
                new Student(13, "raj", 91);

        dao.insertStudent(s1);
        dao.insertStudent(s2);


        // BEFORE UPDATE
        System.out.println("Before Update");
        dao.getAllStudents();
        System.out.println();

        // UPDATE
        dao.updateStudent(95, 1);


        // AFTER UPDATE
        System.out.println("After Update");
        dao.getAllStudents();


        // DELETE
        dao.deleteStudent(2);


        // AFTER DELETE
        System.out.println("After Delete");
        dao.getAllStudents();
    }
}