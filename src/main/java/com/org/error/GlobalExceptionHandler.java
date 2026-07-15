package com.org.error;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler {

	/*
	 * =========================================== Student Not Found
	 * ===========================================
	 */

	@ExceptionHandler(StudentNotFoundException.class)
	public ResponseEntity<ErrorResponse> handleStudentNotFound(StudentNotFoundException ex) {

		return new ResponseEntity<>(ex.getErrorResponse(), HttpStatus.NOT_FOUND);
	}

	/*
	 * =========================================== Student Already Exists
	 * ===========================================
	 */

	@ExceptionHandler(StudentAlreadyExistsException.class)
	public ResponseEntity<ErrorResponse> handleStudentAlreadyExists(StudentAlreadyExistsException ex) {

		return new ResponseEntity<>(ex.getErrorResponse(), HttpStatus.CONFLICT);
	}

	/*
	 * =========================================== Validation Exception
	 * ===========================================
	 */

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<Map<String, String>> handleValidationException(MethodArgumentNotValidException ex) {

		Map<String, String> errors = new HashMap<>();

		ex.getBindingResult().getAllErrors().forEach(error -> {

			String fieldName = ((FieldError) error).getField();
			String errorMessage = error.getDefaultMessage();

			errors.put(fieldName, errorMessage);

		});

		return new ResponseEntity<>(errors, HttpStatus.BAD_REQUEST);
	}

	/*
	 * =========================================== Generic Exception
	 * ===========================================
	 */

	@ExceptionHandler(Exception.class)
	public ResponseEntity<ErrorResponse> handleException(Exception ex) {

		ErrorResponse response = new ErrorResponse(false, 500, ex.getMessage());

		return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
	}

}