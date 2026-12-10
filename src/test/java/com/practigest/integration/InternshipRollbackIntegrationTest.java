package com.practigest.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;

import java.time.LocalDate;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import com.practigest.entity.Company;
import com.practigest.entity.DirectBoss;
import com.practigest.entity.Professor;
import com.practigest.entity.Student;
import com.practigest.service.AuditService;
import com.practigest.service.InternshipService;
import com.practigest.dto.request.InternshipCreateRequest;
import com.practigest.repository.InternshipRepository;
import com.practigest.repository.CompanyRepository;
import com.practigest.repository.DirectBossRepository;
import com.practigest.repository.ProfessorRepository;
import com.practigest.repository.StudentRepository;
import com.practigest.repository.UserRepository;

@SpringBootTest
@EnabledIfEnvironmentVariable(named = "DB_URL", matches = ".+")
@EnabledIfEnvironmentVariable(named = "DB_USERNAME", matches = ".+")
@EnabledIfEnvironmentVariable(named = "DB_PASSWORD", matches = ".+")
@EnabledIfEnvironmentVariable(named = "TEST_PASSWORD_HASH", matches = ".+")
class InternshipRollbackIntegrationTest {

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private StudentRepository studentRepository;

	@Autowired
	private ProfessorRepository professorRepository;

	@Autowired
	private CompanyRepository companyRepository;

	@Autowired
	private DirectBossRepository directBossRepository;

	@Autowired
	private InternshipRepository internshipRepository;

	@Autowired
	private PlatformTransactionManager transactionManager;

	@Test
	void failedAuditRollsBackInternshipCreation() {
		String suffix = UUID.randomUUID().toString();
		String passwordHash = System.getenv("TEST_PASSWORD_HASH");
		Student student = studentRepository.saveAndFlush(new Student("rb-stu-" + suffix, passwordHash,
				"Rollback Student", "rollback-student-" + suffix + "@example.test", "555000001", "Address", true,
				"Career"));
		Professor professor = professorRepository.saveAndFlush(new Professor("rb-prof-" + suffix,
				passwordHash, "Rollback Professor", "rollback-professor-" + suffix + "@example.test", "555000002",
				"Address", true));
		Company company = companyRepository.saveAndFlush(new Company("Rollback Company " + suffix, "Address",
				"555000003", "rollback-company-" + suffix + "@example.test"));
		DirectBoss directBoss = directBossRepository.saveAndFlush(new DirectBoss("Rollback Boss",
				"rollback-boss-" + suffix + "@example.test", "555000004", company));

		AuditService auditService = mock(AuditService.class);
		doThrow(new IllegalStateException("forced audit failure")).when(auditService).record(
				org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any(),
				org.mockito.ArgumentMatchers.any());
		InternshipService service = new InternshipService(internshipRepository, userRepository, studentRepository,
				professorRepository, companyRepository, directBossRepository, auditService);
		long internshipsBefore = internshipRepository.count();

		assertThrows(IllegalStateException.class, () -> new TransactionTemplate(transactionManager)
				.executeWithoutResult(status -> service.create(new InternshipCreateRequest(null, company.getId(),
						directBoss.getId(), professor.getId(), LocalDate.of(2026, 1, 1), LocalDate.of(2026, 2, 1),
						"Rollback"), student.getLoginIdentifier())));

		assertEquals(internshipsBefore, internshipRepository.count());
	}
}
