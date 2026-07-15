package com.org.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.org.dto.StudentResponse;
import com.org.entity.Student;
import com.org.repository.StudentRepository;
import com.org.service.StudentServices;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentRepository studentRepository;

	private static final Logger logger = LoggerFactory.getLogger(StudentController.class);

	private final StudentServices studentServices;

	public StudentController(StudentServices studentServices, StudentRepository studentRepository) {
		this.studentServices = studentServices;
		this.studentRepository = studentRepository;
	}

	/*
	 * =========================================================== CREATE STUDENT
	 * ===========================================================
	 */

	@PostMapping("/createStudent")
	public ResponseEntity<Student> createStudent(@Valid @RequestBody Student student) {

		logger.info("Request received to create Student : {}", student.getStudentName());

		Student savedStudent = studentServices.createStudent(student);

		logger.info("Student created successfully with id : {}", savedStudent.getId());

		return new ResponseEntity<>(savedStudent, HttpStatus.CREATED);
	}

	/*
	 * =========================================================== GET STUDENT BY ID
	 * ===========================================================
	 */

	@GetMapping("/{id}")
	public ResponseEntity<StudentResponse> getStudentById(@PathVariable Long id) {

		logger.info("Fetching Student with id : {}", id);

		StudentResponse student = studentServices.getOneStudent(id);

		logger.info("Student retrieved successfully with id : {}", id);

		return ResponseEntity.ok(student);
	}

	/*
	 * =========================================================== GET ALL STUDENTS
	 * ===========================================================
	 */

	@GetMapping("/getAllStudents")
	public ResponseEntity<Page<StudentResponse>> getAllStudents(Pageable pageable) {

	    logger.info("Fetching all Students");

	    Page<StudentResponse> studentPage = studentServices.getAllStudents(pageable);

	    return ResponseEntity.ok(studentPage);
	}

	/*
	 * =========================================================== UPDATE STUDENT
	 * ===========================================================
	 */

	@PutMapping("/{id}")
	public ResponseEntity<Student> updateStudent(@PathVariable Long id,@Valid @RequestBody Student student) {

		logger.info("Request received to update Student with id : {}", id);

		Student updatedStudent = studentServices.updateStudent(id, student);

		logger.info("Student updated successfully with id : {}", id);

		return ResponseEntity.ok(updatedStudent);
	}

	/*
	 * =========================================================== PATCH STUDENT
	 * ===========================================================
	 */

	@PatchMapping("/{id}")
	public ResponseEntity<Student> patchStudent(@PathVariable Long id,@RequestBody Student student) {
		
		logger.info("Request received to patch Student with id : {}", id);

		Student patchedStudent = studentServices.patchStudent(id, student);

		logger.info("Student patched successfully with id : {}", id);

		return ResponseEntity.ok(patchedStudent);
	}

	/*
	 * =========================================================== DELETE STUDENT
	 * ===========================================================
	 */

	@DeleteMapping("/{id}")
	public ResponseEntity<String> deleteStudent(@PathVariable Long id) {

		logger.info("Request received to delete Student with id : {}", id);

		studentServices.deleteStudent(id);

		logger.info("Student deleted successfully with id : {}", id);

		return ResponseEntity.ok("Student deleted successfully with id : " + id);
	}

}