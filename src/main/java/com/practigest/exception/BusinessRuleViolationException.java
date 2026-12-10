package com.practigest.exception;

// Excepción para reglas de negocio no cumplidas
public class BusinessRuleViolationException extends RuntimeException {

	public BusinessRuleViolationException(String message) {
		super(message);
	}
}
