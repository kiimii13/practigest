package com.practigest.dto.response;

import java.time.LocalDate;
import java.time.LocalDateTime;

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

	public record StudentResponse(
			Long id,
			String fullName,
			String career,
			String email,
			String phone,
			String address) {
	}

	public record CompanyResponse(
			Long id,
			String name,
			String address,
			String phone,
			String email) {
	}

	public record DirectBossResponse(
			Long id,
			String fullName,
			String email,
			String phone) {
	}

	public record ProfessorResponse(
			Long id,
			String fullName,
			String email,
			String phone,
			String address) {
	}
}
