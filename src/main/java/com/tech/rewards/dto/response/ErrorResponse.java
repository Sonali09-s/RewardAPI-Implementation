package com.tech.rewards.dto.response;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Standard error response returned by the API whenever an exception occurs
 * during request processing.
 *
 * <p>
 * This DTO provides a consistent structure for all error responses across the
 * application.
 * </p>
 *
 * Example:
 * 
 * <pre>
 * {
 *   "message": "Reward data not found",
 *   "status": 404,
 *   "timestamp": "2026-06-16T10:30:00"
 * }
 * </pre>
 */

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ErrorResponse {

	/**
	 * Error message describing the failure.
	 */
	private String message;

	/**
	 * HTTP status code associated with the error.
	 */
	private int status;

	/**
	 * Date and time when the error occurred.
	 */
	private LocalDateTime timestamp;

}
