package com.practigest.exception;

import java.time.Instant;

// Error de la API
public record ApiError(
		Instant timestamp,
		int status,
		String error,
		String message,
		String path) {
}
