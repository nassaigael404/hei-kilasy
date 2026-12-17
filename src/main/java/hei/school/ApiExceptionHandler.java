package hei.school;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import hei.school.application.ApplicationException;

@RestControllerAdvice
public class ApiExceptionHandler {

	@ExceptionHandler(ApplicationException.class)
	public ResponseEntity<Map<String, String>> handleApplicationException(ApplicationException exception) {
		int status = switch (exception.getFailureType()) {
			case BAD_REQUEST -> 400;
			case NOT_FOUND -> 404;
			case CONFLICT -> 409;
			case UNPROCESSABLE_ENTITY -> 422;
		};
		return ResponseEntity.status(status).body(Map.of("error", exception.getMessage()));
	}

}