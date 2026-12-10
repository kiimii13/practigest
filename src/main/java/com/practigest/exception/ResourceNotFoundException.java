package com.practigest.exception;

// Excepción para recursos no encontrados
public class ResourceNotFoundException extends RuntimeException {

	public ResourceNotFoundException(String message) {
		super(message);
	}
}
