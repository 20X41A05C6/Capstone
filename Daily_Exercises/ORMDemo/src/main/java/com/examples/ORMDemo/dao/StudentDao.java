package com.examples.ORMDemo.dao;


import java.util.List;

import com.examples.ORMDemo.entity.Student;

public interface StudentDao {

    void saveStudent(Student obj);

    Student getStudent(int rollno);

    List<Student> getAll();
    
    void deleteStudent(int rollno);
}