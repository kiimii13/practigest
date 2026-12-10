package com.practigest.config;

import java.io.IOException;
import java.time.Instant;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import com.practigest.entity.UserType;
import com.practigest.repository.UserRepository;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

	@Bean
	SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		http
			.csrf(csrf -> csrf.disable())
			.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
			.authorizeHttpRequests(authorize -> authorize
					.requestMatchers("/api/v1/internships/**").hasAnyRole("STUDENT", "PROFESSOR")
					.anyRequest().authenticated())
			.httpBasic(basic -> basic.authenticationEntryPoint(
					(request, response, exception) -> writeError(request, response, HttpStatus.UNAUTHORIZED,
							"Authentication is required")))
			.exceptionHandling(exception -> exception
					.authenticationEntryPoint((request, response, authException) -> writeError(request, response,
							HttpStatus.UNAUTHORIZED, "Authentication is required"))
					.accessDeniedHandler((request, response, accessDeniedException) -> writeError(request, response,
							HttpStatus.FORBIDDEN, "Access is denied")));

		return http.build();
	}

	@Bean
	PasswordEncoder passwordEncoder() {
		return PasswordEncoderFactories.createDelegatingPasswordEncoder();
	}

	@Bean
	UserDetailsService userDetailsService(UserRepository userRepository) {
		return username -> userRepository.findByLoginIdentifier(username)
				.map(user -> toUserDetails(user.getLoginIdentifier(), user.getPasswordHash(), user.getUserType(), user.isEnabled()))
				.orElseThrow(() -> new UsernameNotFoundException("User not found"));
	}

	private UserDetails toUserDetails(String username, String passwordHash, UserType userType, boolean enabled) {
		return User.withUsername(username)
				.password(passwordHash)
				.roles(userType.name())
				.disabled(!enabled)
				.build();
	}

	private void writeError(HttpServletRequest request, HttpServletResponse response, HttpStatus status, String message) {
		response.setStatus(status.value());
		response.setContentType(MediaType.APPLICATION_JSON_VALUE);
		try {
			response.getWriter().write("{\"timestamp\":" + json(Instant.now().toString())
					+ ",\"status\":" + status.value()
					+ ",\"error\":" + json(status.getReasonPhrase())
					+ ",\"message\":" + json(message)
					+ ",\"path\":" + json(request.getRequestURI()) + "}");
		} catch (IOException exception) {
			response.reset();
			response.setStatus(status.value());
		}
	}

	private String json(String value) {
		return "\"" + value
				.replace("\\", "\\\\")
				.replace("\"", "\\\"")
				.replace("\r", "\\r")
				.replace("\n", "\\n")
				.replace("\t", "\\t") + "\"";
	}
}
