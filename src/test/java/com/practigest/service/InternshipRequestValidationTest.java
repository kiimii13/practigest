package com.practigest.service;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.Set;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;

import org.junit.jupiter.api.Test;

import com.practigest.dto.request.InternshipCreateRequest;

class InternshipRequestValidationTest {

	private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

	@Test
	void rejectsMissingReferencesAndBlankDescription() {
		InternshipCreateRequest request = new InternshipCreateRequest(null, null, null, null, null, null, " ");

		Set<ConstraintViolation<InternshipCreateRequest>> violations = validator.validate(request);

		assertTrue(violations.stream().anyMatch(violation -> violation.getPropertyPath().toString().equals("companyId")));
		assertTrue(violations.stream().anyMatch(violation -> violation.getPropertyPath().toString().equals("startDate")));
		assertTrue(violations.stream().anyMatch(violation -> violation.getPropertyPath().toString().equals("activitiesDescription")));
	}

	@Test
	void acceptsAWellFormedRequest() {
		InternshipCreateRequest request = new InternshipCreateRequest(1L, 2L, 3L, 4L,
				LocalDate.of(2026, 1, 1), LocalDate.of(2026, 2, 1), "Activities");

		assertTrue(validator.validate(request).isEmpty());
	}
}
