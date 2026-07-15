package com.org.error;

public class StudentNotFoundException extends RuntimeException {

	private final ErrorResponse errorResponse;

	public StudentNotFoundException(Long id) {

		super("Student not found with id : " + id);

		this.errorResponse = new ErrorResponse(false, 404, "Student not found with id : " + id);
	}

	public ErrorResponse getErrorResponse() {
		return errorResponse;
	}

}