package com.dmcustoms.app.exception;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import tools.jackson.databind.exc.InvalidFormatException;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.dmcustoms.app.dto.ErrorResponseDTO;

@RestControllerAdvice
public class GlobalValidationHandler {

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ErrorResponseDTO> handleValidationExceptions(MethodArgumentNotValidException ex) {
		
		Map<String, String> errors = new HashMap<String, String>();
		
		ex.getBindingResult().getAllErrors().forEach((error) -> {
			String fieldName;
			if (error instanceof FieldError fieldError) {
				fieldName = fieldError.getField();
			} else {
				fieldName = error.getObjectName();
			}
			String errorMessage = error.getDefaultMessage();
			errors.put(fieldName, errorMessage);
		});
		
		ErrorResponseDTO errorResponse = new ErrorResponseDTO(HttpStatus.BAD_REQUEST.value(), "Validation error", errors);
		
		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
	}
	
	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ResponseEntity<String> handleJSONDateMappingException(HttpMessageNotReadableException ex) {
		if (ex.getCause() instanceof InvalidFormatException invalidFormatException) {
			if (invalidFormatException.getTargetType().equals(LocalDate.class)) {
				String badValue = invalidFormatException.getValue().toString();
				String message = String.format("Error while data parsing: %s. Use ISO date format (YYYY-MM-DD)", badValue);
				return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(message);
			}
		}
		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Error while parsing JSON");
	}
	
	@ExceptionHandler(ResourceNotFoundException.class)
	public ResponseEntity<ErrorResponseDTO> resourceNotFoundExceptionHandler(ResourceNotFoundException ex) {
		ErrorResponseDTO errorResponse = new ErrorResponseDTO(HttpStatus.BAD_REQUEST.value(), "Exception has occured", Map.of("Message", ex.getMessage()));
		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
	}

	@ExceptionHandler(RoomAlreadyBookedException.class)
	public ResponseEntity<ErrorResponseDTO> handleRoomBookingConflict(RoomAlreadyBookedException ex) {
		ErrorResponseDTO errorResponse = new ErrorResponseDTO(HttpStatus.BAD_REQUEST.value(), "Exception has occured", Map.of("Message", ex.getMessage()));
		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
	}

}














