package com.practigest.exception;

// Excepción para operaciones sin permiso
public class ForbiddenOperationException extends RuntimeException {

	public ForbiddenOperationException(String message) {
		super(message);
	}
}
