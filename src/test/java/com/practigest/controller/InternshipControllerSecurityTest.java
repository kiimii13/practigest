package com.practigest.controller;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.practigest.config.SecurityConfig;
import com.practigest.entity.Student;
import com.practigest.exception.ForbiddenOperationException;
import com.practigest.repository.UserRepository;
import com.practigest.service.InternshipService;

@WebMvcTest(InternshipController.class)
@Import(SecurityConfig.class)
class InternshipControllerSecurityTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@MockitoBean
	private InternshipService internshipService;

	@MockitoBean
	private UserRepository userRepository;

	@Test
	void rejectsRequestsWithoutCredentialsWithUniformJson() throws Exception {
		mockMvc.perform(get("/api/v1/internships"))
				.andExpect(status().isUnauthorized())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
				.andExpect(jsonPath("$.status").value(401))
				.andExpect(jsonPath("$.path").value("/api/v1/internships"));
	}

	@Test
	void returnsForbiddenWhenStudentServiceRejectsUpdate() throws Exception {
		String password = "student-password";
		Student student = new Student("student", passwordEncoder.encode(password), "Student", "student@example.test",
				"555", "Address", true, "Career");
		student.setId(1L);
		when(userRepository.findByLoginIdentifier("student")).thenReturn(Optional.of(student));
		when(internshipService.update(org.mockito.ArgumentMatchers.eq(1L), org.mockito.ArgumentMatchers.any(),
				org.mockito.ArgumentMatchers.eq("student")))
				.thenThrow(new ForbiddenOperationException("Only a professor can perform this operation"));

		mockMvc.perform(put("/api/v1/internships/1")
					.with(httpBasic("student", password))
					.contentType(MediaType.APPLICATION_JSON)
					.content("{\"companyId\":1,\"directBossId\":1,\"supervisorId\":1,"
							+ "\"startDate\":\"2026-01-01\",\"endDate\":\"2026-02-01\","
							+ "\"activitiesDescription\":\"Activities\"}"))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.status").value(403));
	}
}
