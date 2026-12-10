package com.practigest.dto.response;

import java.time.LocalDate;
import java.time.LocalDateTime;

// Datos que devuelve la API de una práctica
public record InternshipResponse(
		Long id,
		LocalDate startDate,
		LocalDate endDate,
		String activitiesDescription,
		StudentResponse student,
		CompanyResponse company,
		DirectBossResponse directBoss,
		ProfessorResponse supervisor,
		LocalDateTime createdAt,
		LocalDateTime updatedAt) {

	// Datos del estudiante
	public record StudentResponse(
			Long id,
			String fullName,
			String career,
			String email,
			String phone,
			String address) {
	}

	// Datos de la empresa
	public record CompanyResponse(
			Long id,
			String name,
			String address,
			String phone,
			String email) {
	}

	// Datos del directo responsable
	public record DirectBossResponse(
			Long id,
			String fullName,
			String email,
			String phone) {
	}

	// Datos del profesor supervisor
	public record ProfessorResponse(
			Long id,
			String fullName,
			String email,
			String phone,
			String address) {
	}
}
