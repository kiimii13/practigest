package com.practigest.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.util.UUID;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.dao.DataIntegrityViolationException;
import com.practigest.entity.Company;
import com.practigest.entity.DirectBoss;
import com.practigest.entity.Internship;
import com.practigest.entity.Professor;
import com.practigest.entity.Student;
import com.practigest.entity.User;
import com.practigest.entity.UserType;
import com.practigest.repository.CompanyRepository;
import com.practigest.repository.DirectBossRepository;
import com.practigest.repository.InternshipRepository;
import com.practigest.repository.ProfessorRepository;
import com.practigest.repository.StudentRepository;
import com.practigest.repository.UserRepository;

@SpringBootTest
@EnabledIfEnvironmentVariable(named = "DB_URL", matches = ".+")
@EnabledIfEnvironmentVariable(named = "DB_USERNAME", matches = ".+")
@EnabledIfEnvironmentVariable(named = "DB_PASSWORD", matches = ".+")
@EnabledIfEnvironmentVariable(named = "TEST_PASSWORD_HASH", matches = ".+")
class InternshipPersistenceIntegrationTest {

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

	@PersistenceContext
	private EntityManager entityManager;

	@Test
	@Transactional
	void persistsRelatedEntitiesAndSingleTableProfiles() {
		String suffix = UUID.randomUUID().toString();
		String passwordHash = System.getenv("TEST_PASSWORD_HASH");

		Student student = studentRepository.saveAndFlush(new Student(
				"s2-stu-" + suffix,
				passwordHash,
				"Etapa 2 Student",
				"stage2-student-" + suffix + "@example.test",
				"555000001",
				"Test address",
				true,
				"Computer Science"));
		Professor professor = professorRepository.saveAndFlush(new Professor(
				"s2-prof-" + suffix,
				passwordHash,
				"Etapa 2 Professor",
				"stage2-professor-" + suffix + "@example.test",
				"555000002",
				"Test address",
				true));
		Company company = companyRepository.saveAndFlush(new Company(
				"Stage 2 Company " + suffix,
				"Company address",
				"555000003",
				"company-" + suffix + "@example.test"));
		DirectBoss directBoss = directBossRepository.saveAndFlush(new DirectBoss(
				"Stage 2 Direct Boss",
				"boss-" + suffix + "@example.test",
				"555000004",
				company));

		Internship internship = internshipRepository.saveAndFlush(new Internship(
				LocalDate.of(2026, 1, 5),
				LocalDate.of(2026, 2, 27),
				"Stage 2 persistence fixture",
				student,
				company,
				directBoss,
				professor));

		entityManager.clear();

		Internship persistedInternship = internshipRepository.findById(internship.getId()).orElseThrow();
		User persistedStudent = userRepository.findByLoginIdentifier(student.getLoginIdentifier()).orElseThrow();
		User persistedProfessor = userRepository.findByLoginIdentifier(professor.getLoginIdentifier()).orElseThrow();

		assertEquals(student.getId(), persistedInternship.getStudent().getId());
		assertEquals(company.getId(), persistedInternship.getCompany().getId());
		assertEquals(directBoss.getId(), persistedInternship.getDirectBoss().getId());
		assertEquals(company.getId(), persistedInternship.getDirectBoss().getCompany().getId());
		assertEquals(professor.getId(), persistedInternship.getSupervisor().getId());
		assertInstanceOf(Student.class, persistedStudent);
		assertInstanceOf(Professor.class, persistedProfessor);
		assertEquals(UserType.STUDENT, persistedStudent.getUserType());
		assertEquals(UserType.PROFESSOR, persistedProfessor.getUserType());
	}

	@Test
	@Transactional
	void rejectsInternshipWithNonexistentCompanyReference() {
		String suffix = UUID.randomUUID().toString();
		String passwordHash = System.getenv("TEST_PASSWORD_HASH");
		Student student = studentRepository.saveAndFlush(new Student("s2fk-stu-" + suffix, passwordHash,
				"FK Student", "stage2-fk-student-" + suffix + "@example.test", "555000001", "Address", true,
				"Career"));
		Professor professor = professorRepository.saveAndFlush(new Professor("s2fk-prof-" + suffix,
				passwordHash, "FK Professor", "stage2-fk-professor-" + suffix + "@example.test", "555000002",
				"Address", true));
		Company company = companyRepository.saveAndFlush(new Company("Stage 2 FK Company " + suffix, "Address",
				"555000003", "stage2-fk-company-" + suffix + "@example.test"));
		DirectBoss directBoss = directBossRepository.saveAndFlush(new DirectBoss("FK Boss",
				"stage2-fk-boss-" + suffix + "@example.test", "555000004", company));
		Company nonexistentCompany = entityManager.getReference(Company.class, Long.MAX_VALUE);

		assertThrows(DataIntegrityViolationException.class, () -> internshipRepository.saveAndFlush(new Internship(
				LocalDate.of(2026, 1, 5), LocalDate.of(2026, 2, 27), "Invalid FK", student, nonexistentCompany,
				directBoss, professor)));
	}
}
