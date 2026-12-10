package com.practigest.config;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.practigest.entity.Student;
import com.practigest.repository.UserRepository;

class SecurityConfigTest {

	private final SecurityConfig securityConfig = new SecurityConfig();

	@Test
	void passwordEncoderStoresNoRawPassword() {
		PasswordEncoder encoder = securityConfig.passwordEncoder();
		String rawPassword = UUID.randomUUID().toString();

		String encodedPassword = encoder.encode(rawPassword);

		assertFalse(encodedPassword.contains(rawPassword));
		assertTrue(encoder.matches(rawPassword, encodedPassword));
	}

	@Test
	void userDetailsServiceLoadsStudentRoleFromMySqlRepository() {
		UserRepository repository = mock(UserRepository.class);
		String loginIdentifier = "security-student-" + UUID.randomUUID();
		String passwordHash = securityConfig.passwordEncoder().encode(UUID.randomUUID().toString());
		Student student = new Student(loginIdentifier, passwordHash, "Test Student",
				"student@example.test", "555000001", "Test address", true, "Computer Science");
		when(repository.findByLoginIdentifier(loginIdentifier)).thenReturn(Optional.of(student));

		UserDetails details = securityConfig.userDetailsService(repository).loadUserByUsername(loginIdentifier);

		assertTrue(details.getAuthorities().stream()
				.anyMatch(authority -> authority.getAuthority().equals("ROLE_STUDENT")));
		assertTrue(details.isEnabled());
	}

	@Test
	void userDetailsServiceRejectsUnknownLoginIdentifier() {
		UserRepository repository = mock(UserRepository.class);
		when(repository.findByLoginIdentifier("unknown")).thenReturn(Optional.empty());

		assertThrows(UsernameNotFoundException.class,
				() -> securityConfig.userDetailsService(repository).loadUserByUsername("unknown"));
	}
}
