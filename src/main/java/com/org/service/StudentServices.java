package com.org.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.org.dto.StudentResponse;
import com.org.entity.Student;

public interface StudentServices {

    Student createStudent(Student student);

    StudentResponse getOneStudent(Long studentId);

    Page<StudentResponse> getAllStudents(Pageable pageable);

    Student updateStudent(Long studentId, Student student);

    Student patchStudent(Long studentId, Student student);

    void deleteStudent(Long studentId);

}