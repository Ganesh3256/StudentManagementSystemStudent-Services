package com.org.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "student")
public class Student {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@NotBlank(message = "Student Name must not be blank")
	@Size(min = 3, max = 100, message = "Student Name should contain 3 to 100 characters")
	@Column(nullable = false)
	private String studentName;

	@NotBlank(message = "Email must not be blank")
	@Email(message = "Invalid Email Format")
	@Column(nullable = false, unique = true)
	private String email;

	@NotBlank(message = "Phone Number must not be blank")
	@Pattern(regexp = "^[0-9]{10}$", message = "Phone Number must contain exactly 10 digits")
	@Column(nullable = false, unique = true)
	private String phone;

	@NotBlank(message = "Gender must not be blank")
	private String gender;

	@NotNull(message = "Course Id must not be null")
	private Long courseId;
	
	public Student() {

	}

	public Student(Long id, String studentName, String email, String phone, String gender, Long courseId) {

		this.id = id;
		this.studentName = studentName;
		this.email = email;
		this.phone = phone;
		this.gender = gender;
		this.courseId = courseId;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getStudentName() {
		return studentName;
	}

	public void setStudentName(String studentName) {
		this.studentName = studentName;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getPhone() {
		return phone;
	}

	public void setPhone(String phone) {
		this.phone = phone;
	}

	public String getGender() {
		return gender;
	}

	public void setGender(String gender) {
		this.gender = gender;
	}

	public Long getCourseId() {
		return courseId;
	}

	public void setCourseId(Long courseId) {
		this.courseId = courseId;
	}

	@Override
	public String toString() {
		return "Student [id=" + id + ", studentName=" + studentName + ", email=" + email + ", phone=" + phone
				+ ", gender=" + gender + ", courseId=" + courseId + "]";
	}

}