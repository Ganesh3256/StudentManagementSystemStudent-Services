package com.org.error;

public class StudentAlreadyExistsException extends RuntimeException {

	private final ErrorResponse errorResponse;

	public StudentAlreadyExistsException(String message) {

		super(message);

		this.errorResponse = new ErrorResponse(false, 409, message);
	}

	public ErrorResponse getErrorResponse() {
		return errorResponse;
	}

}