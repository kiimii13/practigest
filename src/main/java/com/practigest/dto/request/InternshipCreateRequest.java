package com.practigest.dto.request;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

// Datos para crear una práctica
public record InternshipCreateRequest(
		@Positive Long studentId,
		@NotNull @Positive Long companyId,
		@NotNull @Positive Long directBossId,
		@NotNull @Positive Long supervisorId,
		@NotNull LocalDate startDate,
		@NotNull LocalDate endDate,
		@NotBlank @Size(max = 10000) String activitiesDescription) {
}
