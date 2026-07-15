package com.org.dto;

import com.org.entity.Student;
import com.org.feign.CourseResponse;
import com.org.feign.FacultyResponse;

public class StudentResponse {

	private Student student;

	private CourseResponse course;

	private FacultyResponse faculty;

	public Student getStudent() {
		return student;
	}

	public void setStudent(Student student) {
		this.student = student;
	}

	public CourseResponse getCourse() {
		return course;
	}

	public void setCourse(CourseResponse course) {
		this.course = course;
	}

	public FacultyResponse getFaculty() {
		return faculty;
	}

	public void setFaculty(FacultyResponse faculty) {
		this.faculty = faculty;
	}

}
