package com.org.service.impl;

import java.util.concurrent.CompletableFuture;
import com.org.dto.StudentResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.org.dto.StudentResponse;
import com.org.entity.Student;
import com.org.error.StudentAlreadyExistsException;
import com.org.error.StudentNotFoundException;
import com.org.feign.CourseFeignClient;
import com.org.feign.CourseResponse;
import com.org.feign.FacultyFeignClient;
import com.org.feign.FacultyResponse;
import com.org.repository.StudentRepository;
import com.org.service.StudentServices;

import feign.FeignException;

@Service
public class StudentServiceImpl implements StudentServices {

	private static final Logger logger = LoggerFactory.getLogger(StudentServiceImpl.class);

	private final StudentRepository studentRepository;

	private final CourseFeignClient courseFeignClient;

	private final FacultyFeignClient facultyFeignClient;

	public StudentServiceImpl(StudentRepository studentRepository, CourseFeignClient courseFeignClient,
			FacultyFeignClient facultyFeignClient) {

		this.studentRepository = studentRepository;
		this.courseFeignClient = courseFeignClient;
		this.facultyFeignClient = facultyFeignClient;
	}

	/*
	 * =========================================================== CREATE STUDENT
	 * ===========================================================
	 */

	@Override
	public Student createStudent(Student student) {

		logger.info("STUDENT SERVICE START || Creating Student : {}", student.getStudentName());

		// Duplicate Email Validation
		if (studentRepository.existsByEmail(student.getEmail())) {

			logger.error("Email already exists : {}", student.getEmail());

			throw new StudentAlreadyExistsException("Email already exists : " + student.getEmail());
		}

		// Duplicate Phone Validation
		if (studentRepository.existsByPhone(student.getPhone())) {

			logger.error("Phone Number already exists : {}", student.getPhone());

			throw new StudentAlreadyExistsException("Phone Number already exists : " + student.getPhone());
		}

		// Validate Course
		try {

			logger.info("Calling Course Service with Course Id : {}", student.getCourseId());

			CourseResponse course = courseFeignClient.getCourseById(student.getCourseId());

			logger.info("Course Verified Successfully : {}", course.getCourseName());

		} catch (FeignException.NotFound ex) {

			logger.error("Course Not Found with id : {}", student.getCourseId());

			throw new RuntimeException("Course Not Found with id : " + student.getCourseId());

		} catch (Exception ex) {

			logger.error("Course Service Error", ex);

			throw new RuntimeException("Course Service is currently unavailable.");
		}

		Student savedStudent = studentRepository.save(student);

		logger.info("Student Created Successfully with Id : {}", savedStudent.getId());

		return savedStudent;
	}

	/*
	 * =========================================================== GET STUDENT BY ID
	 * ===========================================================
	 */

	@Override
	public StudentResponse getOneStudent(Long studentId) {

		logger.info("Fetching Student By Id : {}", studentId);

		Student student = studentRepository.findById(studentId)
				.orElseThrow(() -> new StudentNotFoundException(studentId));

		logger.info("Student Retrieved Successfully : {}", student.getStudentName());

		/*
		 * ############# Using RestTemplate ############
		 * 
		 * CourseResponse course = restTemplate.getForObject(
		 * "http://COURSE-SERVICE/api/courses/" + student.getCourseId(),
		 * CourseResponse.class);
		 * 
		 * FacultyResponse faculty = restTemplate.getForObject(
		 * "http://FACULTY-SERVICE/api/faculties/" + course.getFacultyId(),
		 * FacultyResponse.class);
		 * 
		 * ==================================================================
		 * 
		 * ResponseEntity<CourseResponse> courseResponse =restTemplate.exchange(
		 * "http://COURSE-SERVICE/api/courses/" + student.getCourseId(), HttpMethod.GET,
		 * null, CourseResponse.class);
		 * 
		 * CourseResponse course = courseResponse.getBody();
		 * 
		 * ResponseEntity<FacultyResponse> facultyResponse = restTemplate.exchange(
		 * "http://FACULTY-SERVICE/api/faculties/" + course.getFacultyId(),
		 * HttpMethod.GET, null, FacultyResponse.class);
		 * 
		 * FacultyResponse faculty = facultyResponse.getBody();
		 * 
		 */

		CompletableFuture<CourseResponse> courseFuture = CompletableFuture
				.supplyAsync(() -> courseFeignClient.getCourseById(student.getCourseId()));

		CompletableFuture<FacultyResponse> facultyFuture = courseFuture.thenCompose(course -> CompletableFuture
				.supplyAsync(() -> facultyFeignClient.getFacultyById(course.getFacultyId())));

		CourseResponse course = courseFuture.join();

		FacultyResponse faculty = facultyFuture.join();

		StudentResponse response = new StudentResponse();

		response.setStudent(student);
		response.setCourse(course);
		response.setFaculty(faculty);

		logger.info("Student Response Prepared Successfully");

		return response;
	}

	/*
	 * =========================================================== GET ALL STUDENTS
	 * ===========================================================
	 */

	@Override
	public Page<StudentResponse> getAllStudents(Pageable pageable) {

		logger.info("Fetching All Students");

		Page<Student> studentPage = studentRepository.findAll(pageable);

		Page<StudentResponse> responsePage = studentPage.map(student -> {

			CompletableFuture<CourseResponse> courseFuture = CompletableFuture
					.supplyAsync(() -> courseFeignClient.getCourseById(student.getCourseId()));

			CompletableFuture<FacultyResponse> facultyFuture = courseFuture.thenCompose(course -> CompletableFuture
					.supplyAsync(() -> facultyFeignClient.getFacultyById(course.getFacultyId())));

			CourseResponse course = courseFuture.join();
			FacultyResponse faculty = facultyFuture.join();

			StudentResponse response = new StudentResponse();

			response.setStudent(student);
			response.setCourse(course);
			response.setFaculty(faculty);

			return response;
		});

		logger.info("Fetched {} Students Successfully", responsePage.getTotalElements());

		return responsePage;
	}

	/*
	 * =========================================================== UPDATE STUDENT
	 * ===========================================================
	 */

	@Override
	public Student updateStudent(Long studentId, Student student) {

		logger.info("Updating Student with Id : {}", studentId);

		Student existing = studentRepository.findById(studentId)
				.orElseThrow(() -> new StudentNotFoundException(studentId));

		// Duplicate Email Validation
		if (!existing.getEmail().equalsIgnoreCase(student.getEmail())
				&& studentRepository.existsByEmail(student.getEmail())) {

			logger.error("Email already exists : {}", student.getEmail());

			throw new StudentAlreadyExistsException("Email already exists : " + student.getEmail());
		}

		// Duplicate Phone Validation
		if (!existing.getPhone().equals(student.getPhone()) && studentRepository.existsByPhone(student.getPhone())) {

			logger.error("Phone already exists : {}", student.getPhone());

			throw new StudentAlreadyExistsException("Phone already exists : " + student.getPhone());
		}

		// Validate Course
		try {

			logger.info("Calling Course Service with Course Id : {}", student.getCourseId());

			CourseResponse course = courseFeignClient.getCourseById(student.getCourseId());

			logger.info("Course Verified Successfully : {}", course.getCourseName());

		} catch (FeignException.NotFound ex) {

			logger.error("Course Not Found with Id : {}", student.getCourseId());

			throw new RuntimeException("Course Not Found with Id : " + student.getCourseId());

		} catch (Exception ex) {

			logger.error("Course Service Error", ex);

			throw new RuntimeException("Course Service is currently unavailable.");
		}

		existing.setStudentName(student.getStudentName());
		existing.setEmail(student.getEmail());
		existing.setPhone(student.getPhone());
		existing.setGender(student.getGender());
		existing.setCourseId(student.getCourseId());

		Student updatedStudent = studentRepository.save(existing);

		logger.info("Student Updated Successfully with Id : {}", updatedStudent.getId());

		return updatedStudent;
	}

	/*
	 * =========================================================== PATCH STUDENT
	 * ===========================================================
	 */

	@Override
	public Student patchStudent(Long studentId, Student student) {

		logger.info("Patching Student with Id : {}", studentId);

		Student existing = studentRepository.findById(studentId)
				.orElseThrow(() -> new StudentNotFoundException(studentId));

		if (student.getStudentName() != null) {
			existing.setStudentName(student.getStudentName());
		}

		if (student.getEmail() != null) {

			if (!existing.getEmail().equalsIgnoreCase(student.getEmail())
					&& studentRepository.existsByEmail(student.getEmail())) {

				throw new StudentAlreadyExistsException("Email already exists : " + student.getEmail());
			}

			existing.setEmail(student.getEmail());
		}

		if (student.getPhone() != null) {

			if (!existing.getPhone().equals(student.getPhone())
					&& studentRepository.existsByPhone(student.getPhone())) {

				throw new StudentAlreadyExistsException("Phone already exists : " + student.getPhone());
			}

			existing.setPhone(student.getPhone());
		}

		if (student.getGender() != null) {
			existing.setGender(student.getGender());
		}

		if (student.getCourseId() != null) {

			try {

				CourseResponse course = courseFeignClient.getCourseById(student.getCourseId());

				logger.info("Course Verified Successfully : {}", course.getCourseName());

			} catch (FeignException.NotFound ex) {

				throw new RuntimeException("Course Not Found with Id : " + student.getCourseId());

			} catch (Exception ex) {

				throw new RuntimeException("Course Service is currently unavailable.");
			}

			existing.setCourseId(student.getCourseId());
		}

		Student patchedStudent = studentRepository.save(existing);

		logger.info("Student Patched Successfully with Id : {}", patchedStudent.getId());

		return patchedStudent;
	}

	/*
	 * =========================================================== DELETE STUDENT
	 * ===========================================================
	 */

	@Override
	public void deleteStudent(Long studentId) {

		logger.info("Deleting Student with Id : {}", studentId);

		Student existing = studentRepository.findById(studentId)
				.orElseThrow(() -> new StudentNotFoundException(studentId));

		studentRepository.delete(existing);

		logger.info("Student Deleted Successfully with Id : {}", studentId);
	}

}