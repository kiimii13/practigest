package com.practigest.controller;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import com.practigest.dto.request.InternshipCreateRequest;
import com.practigest.dto.request.InternshipUpdateRequest;
import com.practigest.dto.response.InternshipResponse;
import com.practigest.service.InternshipService;

@RestController
@RequestMapping("/api/v1/internships")
public class InternshipController {

	private final InternshipService internshipService;

	public InternshipController(InternshipService internshipService) {
		this.internshipService = internshipService;
	}

	// Crear una nueva práctica
	@PostMapping
	public ResponseEntity<InternshipResponse> create(@Valid @RequestBody InternshipCreateRequest request,
			Authentication authentication, UriComponentsBuilder uriBuilder) {
		InternshipResponse response = internshipService.create(request, authentication.getName());
		return ResponseEntity.created(uriBuilder.path("/api/v1/internships/{id}").build(response.id())).body(response);
	}

	// Obtener todas las prácticas
	@GetMapping
	public List<InternshipResponse> findAll(Authentication authentication) {
		return internshipService.findAll(authentication.getName());
	}

	// Obtener una práctica por su ID
	@GetMapping("/{id}")
	public InternshipResponse findById(@PathVariable Long id, Authentication authentication) {
		return internshipService.findById(id, authentication.getName());
	}

	// Actualizar una práctica
	@PutMapping("/{id}")
	public InternshipResponse update(@PathVariable Long id, @Valid @RequestBody InternshipUpdateRequest request,
			Authentication authentication) {
		return internshipService.update(id, request, authentication.getName());
	}

	// Eliminar una práctica
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> delete(@PathVariable Long id, Authentication authentication) {
		internshipService.delete(id, authentication.getName());
		return ResponseEntity.noContent().build();
	}
}
