package com.practigest.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import java.util.List;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.practigest.entity.AuditAction;
import com.practigest.entity.AuditRecord;
import com.practigest.entity.Internship;
import com.practigest.entity.Student;
import com.practigest.repository.AuditRecordRepository;

class AuditServiceTest {

	@Test
	void storesValidJsonChangesWithoutRawSecrets() {
		AuditRecordRepository repository = mock(AuditRecordRepository.class);
		AuditService service = new AuditService(repository);
		Student actor = new Student("student", "{bcrypt}hash", "Student", "student@example.test", "555", "Address",
				true, "Career");
		Internship internship = new Internship(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 2, 1), "Activities",
				null, null, null, null);
		internship.setId(12L);

		service.record(AuditAction.DELETE, internship, actor,
				List.of(new AuditService.Change("activitiesDescription", "A \"quoted\" value", null)));

		ArgumentCaptor<AuditRecord> captor = ArgumentCaptor.forClass(AuditRecord.class);
		verify(repository).save(captor.capture());
		AuditRecord saved = captor.getValue();
		assertEquals(AuditAction.DELETE, saved.getAction());
		assertEquals(12L, saved.getEntityId());
		assertEquals("[{\"field\":\"activitiesDescription\",\"before\":\"A \\\"quoted\\\" value\",\"after\":null}]",
				saved.getChanges());
	}
}
