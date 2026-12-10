package com.practigest.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.eq;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.practigest.service.AuditService;
import com.practigest.dto.request.InternshipCreateRequest;
import com.practigest.entity.AuditAction;
import com.practigest.dto.request.InternshipUpdateRequest;
import com.practigest.entity.Company;
import com.practigest.entity.DirectBoss;
import com.practigest.entity.Internship;
import com.practigest.entity.Professor;
import com.practigest.entity.Student;
import com.practigest.exception.BusinessRuleViolationException;
import com.practigest.exception.ForbiddenOperationException;
import com.practigest.repository.CompanyRepository;
import com.practigest.repository.DirectBossRepository;
import com.practigest.repository.InternshipRepository;
import com.practigest.repository.ProfessorRepository;
import com.practigest.repository.StudentRepository;
import com.practigest.repository.UserRepository;

class InternshipServiceTest {

	private final InternshipRepository internshipRepository = mock(InternshipRepository.class);
	private final UserRepository userRepository = mock(UserRepository.class);
	private final StudentRepository studentRepository = mock(StudentRepository.class);
	private final ProfessorRepository professorRepository = mock(ProfessorRepository.class);
	private final CompanyRepository companyRepository = mock(CompanyRepository.class);
	private final DirectBossRepository directBossRepository = mock(DirectBossRepository.class);
	private final AuditService auditService = mock(AuditService.class);
	private final InternshipService service = new InternshipService(internshipRepository, userRepository,
			studentRepository, professorRepository, companyRepository, directBossRepository, auditService);

	@Test
	void studentCreatesOwnInternship() {
		Student student = student(1L);
		Company company = company(10L);
		DirectBoss directBoss = directBoss(20L, company);
		Professor professor = professor(30L);
		when(userRepository.findByLoginIdentifier("student")).thenReturn(Optional.of(student));
		when(companyRepository.findById(10L)).thenReturn(Optional.of(company));
		when(directBossRepository.findById(20L)).thenReturn(Optional.of(directBoss));
		when(professorRepository.findById(30L)).thenReturn(Optional.of(professor));
		when(internshipRepository.save(any(Internship.class))).thenAnswer(invocation -> {
			Internship internship = invocation.getArgument(0);
			internship.setId(40L);
			return internship;
		});

		var response = service.create(new InternshipCreateRequest(null, 10L, 20L, 30L,
				LocalDate.of(2026, 1, 1), LocalDate.of(2026, 2, 1), "Activities"), "student");

		assertEquals(40L, response.id());
		assertEquals(1L, response.student().id());
		assertEquals("Student 1", response.student().fullName());
		assertEquals("Career", response.student().career());
		assertEquals("student1@example.test", response.student().email());
		assertEquals("555000001", response.student().phone());
		assertEquals("Address", response.student().address());
		assertEquals("Company 10", response.company().name());
		assertEquals("Address", response.company().address());
		assertEquals("555000003", response.company().phone());
		assertEquals("company10@example.test", response.company().email());
		assertEquals("Boss 20", response.directBoss().fullName());
		assertEquals("boss20@example.test", response.directBoss().email());
		assertEquals("555000004", response.directBoss().phone());
		assertEquals("Professor 30", response.supervisor().fullName());
		assertEquals("professor30@example.test", response.supervisor().email());
		assertEquals("555000002", response.supervisor().phone());
		assertEquals("Address", response.supervisor().address());
		verify(auditService).record(eq(AuditAction.CREATE), any(Internship.class), eq(student), any());
	}

	@Test
	void rejectsEndDateEqualToStartDate() {
		Student student = student(1L);
		when(userRepository.findByLoginIdentifier("student")).thenReturn(Optional.of(student));

		assertThrows(BusinessRuleViolationException.class, () -> service.create(new InternshipCreateRequest(null,
				10L, 20L, 30L, LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 1), "Activities"), "student"));
	}

	@Test
	void studentCannotReadAnotherStudentsInternship() {
		Student actor = student(1L);
		Student owner = student(2L);
		Internship internship = new Internship(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 2, 1), "Activities",
				owner, company(10L), directBoss(20L, company(10L)), professor(30L));
		internship.setId(40L);
		internship.setStudent(owner);
		when(userRepository.findByLoginIdentifier("student")).thenReturn(Optional.of(actor));
		when(internshipRepository.findById(40L)).thenReturn(Optional.of(internship));

		assertThrows(ForbiddenOperationException.class, () -> service.findById(40L, "student"));
	}

	@Test
	void studentCannotUpdateOrDelete() {
		Student student = student(1L);
		when(userRepository.findByLoginIdentifier("student")).thenReturn(Optional.of(student));

		assertThrows(ForbiddenOperationException.class, () -> service.update(40L,
				new InternshipUpdateRequest(10L, 20L, 30L, LocalDate.of(2026, 1, 1),
						LocalDate.of(2026, 2, 1), "Activities"),
				"student"));
		assertThrows(ForbiddenOperationException.class, () -> service.delete(40L, "student"));
	}

	private Student student(Long id) {
		Student student = new Student("student-" + id, UUID.randomUUID().toString(), "Student " + id,
				"student" + id + "@example.test", "555000001", "Address", true, "Career");
		student.setId(id);
		return student;
	}

	private Professor professor(Long id) {
		Professor professor = new Professor("professor-" + id, UUID.randomUUID().toString(), "Professor " + id,
				"professor" + id + "@example.test", "555000002", "Address", true);
		professor.setId(id);
		return professor;
	}

	private Company company(Long id) {
		Company company = new Company("Company " + id, "Address", "555000003", "company" + id + "@example.test");
		company.setId(id);
		return company;
	}

	private DirectBoss directBoss(Long id, Company company) {
		DirectBoss directBoss = new DirectBoss("Boss " + id, "boss" + id + "@example.test", "555000004", company);
		directBoss.setId(id);
		return directBoss;
	}
}
