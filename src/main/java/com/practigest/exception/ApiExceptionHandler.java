package com.practigest.exception;

import java.time.Instant;
import java.util.stream.Collectors;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

// Errores de la API
@RestControllerAdvice
public class ApiExceptionHandler {

	// 400: campos que no cumplen las validaciones
	@ExceptionHandler(MethodArgumentNotValidException.class)
	ResponseEntity<ApiError> handleValidation(MethodArgumentNotValidException exception, HttpServletRequest request) {
		String message = exception.getBindingResult().getFieldErrors().stream()
				.map(error -> error.getField() + ": " + error.getDefaultMessage())
				.collect(Collectors.joining(", "));
		return error(HttpStatus.BAD_REQUEST, message, request);
	}

	// 400: JSON mal formado
	@ExceptionHandler(HttpMessageNotReadableException.class)
	ResponseEntity<ApiError> handleUnreadableMessage(HttpServletRequest request) {
		return error(HttpStatus.BAD_REQUEST, "El cuerpo de la solicitud no es válido", request);
	}

	// 400: parámetro con tipo incorrecto
	@ExceptionHandler(MethodArgumentTypeMismatchException.class)
	ResponseEntity<ApiError> handleTypeMismatch(HttpServletRequest request) {
		return error(HttpStatus.BAD_REQUEST, "Un parámetro de la solicitud tiene un tipo inválido", request);
	}

	// 400: datos que no cumplen las validaciones al guardar
	@ExceptionHandler(ConstraintViolationException.class)
	ResponseEntity<ApiError> handleConstraintViolation(ConstraintViolationException exception, HttpServletRequest request) {
		String message = exception.getConstraintViolations().stream()
				.map(violation -> violation.getPropertyPath() + ": " + violation.getMessage())
				.collect(Collectors.joining(", "));
		return error(HttpStatus.BAD_REQUEST, message, request);
	}

	// 400: regla de negocio no cumplida (ej. fechas inválidas)
	@ExceptionHandler(BusinessRuleViolationException.class)
	ResponseEntity<ApiError> handleBusinessRule(BusinessRuleViolationException exception, HttpServletRequest request) {
		return error(HttpStatus.BAD_REQUEST, exception.getMessage(), request);
	}

	// 404: registro no encontrado
	@ExceptionHandler(ResourceNotFoundException.class)
	ResponseEntity<ApiError> handleNotFound(ResourceNotFoundException exception, HttpServletRequest request) {
		return error(HttpStatus.NOT_FOUND, exception.getMessage(), request);
	}

	// 404: ruta que no existe
	@ExceptionHandler(NoResourceFoundException.class)
	ResponseEntity<ApiError> handleNoResource(HttpServletRequest request) {
		return error(HttpStatus.NOT_FOUND, "La ruta solicitada no existe", request);
	}

	// 403: el usuario no tiene permiso
	@ExceptionHandler({ForbiddenOperationException.class, AccessDeniedException.class})
	ResponseEntity<ApiError> handleForbidden(RuntimeException exception, HttpServletRequest request) {
		return error(HttpStatus.FORBIDDEN, exception.getMessage(), request);
	}

	// 409: conflicto con datos de la base
	@ExceptionHandler(DataIntegrityViolationException.class)
	ResponseEntity<ApiError> handleConflict(HttpServletRequest request) {
		return error(HttpStatus.CONFLICT, "La operación entra en conflicto con los datos guardados", request);
	}

	// 500: cualquier otro error
	@ExceptionHandler(Exception.class)
	ResponseEntity<ApiError> handleUnexpected(HttpServletRequest request) {
		return error(HttpStatus.INTERNAL_SERVER_ERROR, "Error inesperado del servidor", request);
	}

	// Armar la respuesta de error
	private ResponseEntity<ApiError> error(HttpStatus status, String message, HttpServletRequest request) {
		ApiError body = new ApiError(Instant.now(), status.value(), status.getReasonPhrase(), message, request.getRequestURI());
		return ResponseEntity.status(status).body(body);
	}
}