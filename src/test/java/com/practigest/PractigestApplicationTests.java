package com.practigest;
import static org.mockito.Mockito.mock;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;

import com.practigest.repository.AuditRecordRepository;
import com.practigest.repository.CompanyRepository;
import com.practigest.repository.DirectBossRepository;
import com.practigest.repository.InternshipRepository;
import com.practigest.repository.ProfessorRepository;
import com.practigest.repository.StudentRepository;
import com.practigest.repository.UserRepository;

@SpringBootTest(properties = {
		"spring.autoconfigure.exclude=org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration,"
				+ "org.springframework.boot.hibernate.autoconfigure.HibernateJpaAutoConfiguration,"
				+ "org.springframework.boot.data.jpa.autoconfigure.DataJpaRepositoriesAutoConfiguration,"
				+ "org.springframework.boot.mongodb.autoconfigure.MongoAutoConfiguration,"
				+ "org.springframework.boot.data.mongodb.autoconfigure.DataMongoAutoConfiguration,"
				+ "org.springframework.boot.data.mongodb.autoconfigure.DataMongoRepositoriesAutoConfiguration"
})
@Import(PractigestApplicationTests.TestDependencies.class)
class PractigestApplicationTests {

	@Test
	void contextLoads() {
	}

	@TestConfiguration(proxyBeanMethods = false)
	static class TestDependencies {

		@Bean
		UserRepository userRepository() {
			return mock(UserRepository.class);
		}

		@Bean
		InternshipRepository internshipRepository() {
			return mock(InternshipRepository.class);
		}

		@Bean
		StudentRepository studentRepository() {
			return mock(StudentRepository.class);
		}

		@Bean
		ProfessorRepository professorRepository() {
			return mock(ProfessorRepository.class);
		}

		@Bean
		CompanyRepository companyRepository() {
			return mock(CompanyRepository.class);
		}

		@Bean
		DirectBossRepository directBossRepository() {
			return mock(DirectBossRepository.class);
		}
		@Bean
		AuditRecordRepository auditRecordRepository() {
			return mock(AuditRecordRepository.class);
		}
	}
}
