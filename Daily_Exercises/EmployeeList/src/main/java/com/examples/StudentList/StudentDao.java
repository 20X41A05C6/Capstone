package com.examples.StudentList;

public interface StudentDao {

    void insertStudent(Student student);

    void getAllStudents();

    void updateStudent(double marks, int id);

    void deleteStudent(int id);
}