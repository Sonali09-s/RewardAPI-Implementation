package com.tech.rewards.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import com.tech.rewards.dto.response.ErrorResponse;

import jakarta.validation.ConstraintViolationException;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Centralized exception handling interceptor for all REST controllers in the
 * application.
 * <p>
 * This class catches thrown exceptions across the request-response lifecycle
 * and normalizes them into structured, uniform JSON error payloads for client
 * consumption.
 * </p>
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

	/**
	 * Intercepts instances where a requested data entity cannot be located in
	 * persistence.
	 *
	 * @param ex the caught {@link ResourceNotFoundException} containing specific
	 *           contextual details
	 * @return a {@link ResponseEntity} containing a structured 404 Not Found error
	 *         body map
	 */
	@ExceptionHandler(ResourceNotFoundException.class)
	public ResponseEntity<ErrorResponse> handleNotFound(ResourceNotFoundException ex) {

//        Map<String, Object> error = new HashMap<>();
		ErrorResponse errorResponse = new ErrorResponse(ex.getMessage(), HttpStatus.NOT_FOUND.value(),
				LocalDateTime.now());

		return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
	}

	/**
	 * Handles business logic rule violations caused by invalid program arguments.
	 * Typically thrown when input data patterns violate calculator constraints.
	 *
	 * @param ex the caught {@link IllegalArgumentException} indicating improper
	 *           parameter inputs
	 * @return a {@link ResponseEntity} containing a structured 400 Bad Request
	 *         errorResponseDTO
	 */
	@ExceptionHandler(IllegalArgumentException.class)
	public ResponseEntity<ErrorResponse> handleBadRequest(IllegalArgumentException ex) {

		ErrorResponse errorResponse = new ErrorResponse(ex.getMessage(), HttpStatus.BAD_REQUEST.value(),
				LocalDateTime.now());

		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
	}

	/**
	 * Catch-all fallback handler for unhandled runtime exceptions. Prevents
	 * critical internal application stack traces from leaking out to public API
	 * consumers.
	 *
	 * @param ex the basic generic {@link Exception} caught by the framework context
	 *           wrapper
	 * @return a {@link ResponseEntity} containing a structured 500 Internal Server
	 *         Error body map
	 */
	@ExceptionHandler(Exception.class)
	public ResponseEntity<ErrorResponse> handleGeneric(Exception ex) {

		ErrorResponse errorResponse = new ErrorResponse(ex.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR.value(),
				LocalDateTime.now());

		return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
	}

	/**
	 * Handles complex object validation structure errors when `@Valid` or
	 * `@Validated` binds fail on structured data transfer structures (DTOs).
	 *
	 * @param ex the framework managed structural schema error compilation wrapper
	 *           object
	 * @return a {@link ResponseEntity} containing a structured 400 Bad Request
	 *         error body map
	 */
	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex) {

		ErrorResponse errorResponse = new ErrorResponse(ex.getMessage(), HttpStatus.BAD_REQUEST.value(),
				LocalDateTime.now());

		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
	}

	/**
	 * Handles single-parameter input constraint rule violations. Intercepts issues
	 * such as URL path parameters violating minimum sizing thresholds like
	 * `@Min(1)`.
	 *
	 * @param ex the low-level data layer or controller param validation boundary
	 *           failure reference
	 * @return a {@link ResponseEntity} containing a structured 400 Bad Request
	 *         error body map
	 */
	@ExceptionHandler(ConstraintViolationException.class)
	public ResponseEntity<ErrorResponse> handleConstraint(ConstraintViolationException ex) {

		ErrorResponse errorResponse = new ErrorResponse(ex.getMessage(), HttpStatus.BAD_REQUEST.value(),
				LocalDateTime.now());

		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
	}
	
	/**
     * Intercepts framework type mismatch exceptions when request parameters or path variables 
     * cannot be parsed into the expected Java data types.
     * <p>
     * For example, this method catches situations where an alphabetical string is passed into a 
     * URL path variable that expects a numeric {@link Long} identifier (e.g., {@code /api/rewards/abc}).
     * </p>
     *
     * @param ex the {@link MethodArgumentTypeMismatchException} thrown by the Spring framework
     * @return a {@link ResponseEntity} wrapping the structured {@link ErrorResponse} with an HTTP 400 Bad Request status
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleTypeMismatch(
            MethodArgumentTypeMismatchException ex) {
    	
    	ErrorResponse errorResponse = new ErrorResponse(ex.getMessage(), HttpStatus.BAD_REQUEST.value(),
				LocalDateTime.now());

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(errorResponse);
    }
    
    /**
     * Intercepts framework exceptions thrown when a required query parameter is completely 
     * missing from the incoming HTTP request payload.
     * <p>
     * This ensures that endpoints enforcing mandatory inputs (such as {@code startDate} or {@code endDate}) 
     * gracefully reject malformed client requests with an explicit bad request structure instead of 
     * throwing unhandled internal runtime errors.
     * </p>
     *
     * @param ex the {@link MissingServletRequestParameterException} thrown by the Spring framework
     * @return a {@link ResponseEntity} wrapping the structured {@link ErrorResponse} with an HTTP 400 Bad Request status
     */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErrorResponse> handleMissingParams(MissingServletRequestParameterException ex) {
    	ErrorResponse errorResponse = new ErrorResponse(ex.getMessage(), HttpStatus.BAD_REQUEST.value(),
				LocalDateTime.now());
        
    	 return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                 .body(errorResponse);
    }

}