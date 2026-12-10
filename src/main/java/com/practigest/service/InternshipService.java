package com.practigest.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.practigest.dto.request.InternshipCreateRequest;
import com.practigest.dto.request.InternshipUpdateRequest;
import com.practigest.dto.response.InternshipResponse;
import com.practigest.entity.AuditAction;
import com.practigest.entity.Company;
import com.practigest.entity.DirectBoss;
import com.practigest.entity.Internship;
import com.practigest.entity.Professor;
import com.practigest.entity.Student;
import com.practigest.entity.User;
import com.practigest.exception.BusinessRuleViolationException;
import com.practigest.exception.ForbiddenOperationException;
import com.practigest.exception.ResourceNotFoundException;
import com.practigest.repository.CompanyRepository;
import com.practigest.repository.DirectBossRepository;
import com.practigest.repository.InternshipRepository;
import com.practigest.repository.ProfessorRepository;
import com.practigest.repository.StudentRepository;
import com.practigest.repository.UserRepository;


// Servicio con la lógica de negocio
@Service
public class InternshipService {

	private final InternshipRepository internshipRepository;
	private final UserRepository userRepository;
	private final StudentRepository studentRepository;
	private final ProfessorRepository professorRepository;
	private final CompanyRepository companyRepository;
	private final DirectBossRepository directBossRepository;
	private final AuditService auditService;

	public InternshipService(InternshipRepository internshipRepository, UserRepository userRepository,
			StudentRepository studentRepository, ProfessorRepository professorRepository,
			CompanyRepository companyRepository, DirectBossRepository directBossRepository, AuditService auditService) {
		this.internshipRepository = internshipRepository;
		this.userRepository = userRepository;
		this.studentRepository = studentRepository;
		this.professorRepository = professorRepository;
		this.companyRepository = companyRepository;
		this.directBossRepository = directBossRepository;
		this.auditService = auditService;
	}

	// Crear una práctica 
	@Transactional
	public InternshipResponse create(InternshipCreateRequest request, String loginIdentifier) {
		User actor = loadUser(loginIdentifier);
		Student student = resolveStudent(request.studentId(), actor);
		validateDates(request.startDate(), request.endDate());

		Internship internship = new Internship(request.startDate(), request.endDate(), request.activitiesDescription(),
				student, null, null, null);
		applyRelations(internship, request.companyId(), request.directBossId(), request.supervisorId());
		Internship saved = internshipRepository.save(internship);

		auditService.record(AuditAction.CREATE, saved, actor, List.of(
				new AuditService.Change("startDate", null, saved.getStartDate().toString()),
				new AuditService.Change("endDate", null, saved.getEndDate().toString()),
				new AuditService.Change("activitiesDescription", null, saved.getActivitiesDescription()),
				new AuditService.Change("studentId", null, saved.getStudent().getId()),
				new AuditService.Change("companyId", null, saved.getCompany().getId()),
				new AuditService.Change("directBossId", null, saved.getDirectBoss().getId()),
				new AuditService.Change("supervisorId", null, saved.getSupervisor().getId())));
		return toResponse(saved);
	}

	// Listar prácticas
	@Transactional(readOnly = true)
	public List<InternshipResponse> findAll(String loginIdentifier) {
		User actor = loadUser(loginIdentifier);
		if (actor instanceof Student student) {
			return internshipRepository.findByStudent_Id(student.getId()).stream().map(this::toResponse).toList();
		}
		if (actor instanceof Professor) {
			return internshipRepository.findAll().stream().map(this::toResponse).toList();
		}
		throw new ForbiddenOperationException("El perfil del usuario no puede acceder a las prácticas");
	}

	// Buscar una práctica por id
	@Transactional(readOnly = true)
	public InternshipResponse findById(Long id, String loginIdentifier) {
		User actor = loadUser(loginIdentifier);
		Internship internship = loadInternship(id);
		assertCanRead(internship, actor);
		return toResponse(internship);
	}

	// Actualizar una práctica
	@Transactional
	public InternshipResponse update(Long id, InternshipUpdateRequest request, String loginIdentifier) {
		User actor = loadUser(loginIdentifier);
		assertProfessor(actor);
		validateDates(request.startDate(), request.endDate());

		Internship internship = loadInternship(id);
		List<AuditService.Change> changes = new java.util.ArrayList<>();
		addChange(changes, "startDate", internship.getStartDate().toString(), request.startDate().toString());
		addChange(changes, "endDate", internship.getEndDate().toString(), request.endDate().toString());
		addChange(changes, "activitiesDescription", internship.getActivitiesDescription(),
				request.activitiesDescription());
		addChange(changes, "companyId", internship.getCompany().getId(), request.companyId());
		addChange(changes, "directBossId", internship.getDirectBoss().getId(), request.directBossId());
		addChange(changes, "supervisorId", internship.getSupervisor().getId(), request.supervisorId());

		internship.setStartDate(request.startDate());
		internship.setEndDate(request.endDate());
		internship.setActivitiesDescription(request.activitiesDescription());
		applyRelations(internship, request.companyId(), request.directBossId(), request.supervisorId());
		Internship saved = internshipRepository.save(internship);

		auditService.record(AuditAction.UPDATE, saved, actor, changes);
		return toResponse(saved);
	}

	// Eliminar una práctica
	@Transactional
	public void delete(Long id, String loginIdentifier) {
		User actor = loadUser(loginIdentifier);
		assertProfessor(actor);
		Internship internship = loadInternship(id);
		internshipRepository.delete(internship);

		auditService.record(AuditAction.DELETE, internship, actor, List.of(
				new AuditService.Change("startDate", internship.getStartDate().toString(), null),
				new AuditService.Change("endDate", internship.getEndDate().toString(), null),
				new AuditService.Change("activitiesDescription", internship.getActivitiesDescription(), null),
				new AuditService.Change("studentId", internship.getStudent().getId(), null),
				new AuditService.Change("companyId", internship.getCompany().getId(), null),
				new AuditService.Change("directBossId", internship.getDirectBoss().getId(), null),
				new AuditService.Change("supervisorId", internship.getSupervisor().getId(), null)));
	}

	// Agregar un cambio solo si el valor es distinto
	private void addChange(List<AuditService.Change> changes, String field, Object before, Object after) {
		if (!java.util.Objects.equals(before, after)) {
			changes.add(new AuditService.Change(field, before, after));
		}
	}

	// Buscar el usuario que inició sesión
	private User loadUser(String loginIdentifier) {
		return userRepository.findByLoginIdentifier(loginIdentifier)
				.orElseThrow(() -> new ResourceNotFoundException("No se encontró el usuario autenticado"));
	}

	// Definir el estudiante de la práctica según el rol
	private Student resolveStudent(Long requestedStudentId, User actor) {
		if (actor instanceof Student student) {
			if (requestedStudentId != null && !requestedStudentId.equals(student.getId())) {
				throw new ForbiddenOperationException("Un estudiante solo puede crear sus propias prácticas");
			}
			return student;
		}
		assertProfessor(actor);
		if (requestedStudentId == null) {
			throw new BusinessRuleViolationException("El profesor debe indicar el studentId");
		}
		return studentRepository.findById(requestedStudentId)
				.orElseThrow(() -> new ResourceNotFoundException("No se encontró el estudiante"));
	}

	// Asignar empresa, jefe directo y supervisor
	private void applyRelations(Internship internship, Long companyId, Long directBossId, Long supervisorId) {
		Company company = companyRepository.findById(companyId)
				.orElseThrow(() -> new ResourceNotFoundException("No se encontró la empresa"));
		DirectBoss directBoss = directBossRepository.findById(directBossId)
				.orElseThrow(() -> new ResourceNotFoundException("No se encontró el jefe directo"));
		Professor supervisor = professorRepository.findById(supervisorId)
				.orElseThrow(() -> new ResourceNotFoundException("No se encontró el profesor supervisor"));
		if (!company.getId().equals(directBoss.getCompany().getId())) {
			throw new BusinessRuleViolationException("El jefe directo no pertenece a la empresa seleccionada");
		}
		internship.setCompany(company);
		internship.setDirectBoss(directBoss);
		internship.setSupervisor(supervisor);
	}

	// Buscar una práctica o lanzar 404
	private Internship loadInternship(Long id) {
		return internshipRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("No se encontró la práctica"));
	}

	// Validar que el usuario pueda ver la práctica
	private void assertCanRead(Internship internship, User actor) {
		if (actor instanceof Professor) {
			return;
		}
		if (actor instanceof Student student && student.getId().equals(internship.getStudent().getId())) {
			return;
		}
		throw new ForbiddenOperationException("El estudiante no puede acceder a esta práctica");
	}

	// Validar que el usuario sea profesor
	private void assertProfessor(User actor) {
		if (!(actor instanceof Professor)) {
			throw new ForbiddenOperationException("Solo un profesor puede realizar esta operación");
		}
	}

	// Validar que la fecha de término sea posterior a la de inicio
	private void validateDates(LocalDate startDate, LocalDate endDate) {
		if (!endDate.isAfter(startDate)) {
			throw new BusinessRuleViolationException("La fecha de término debe ser posterior a la fecha de inicio");
		}
	}

	// Convertir la entidad a la respuesta de la API
	private InternshipResponse toResponse(Internship internship) {
		Student student = internship.getStudent();
		Company company = internship.getCompany();
		DirectBoss directBoss = internship.getDirectBoss();
		Professor supervisor = internship.getSupervisor();

		return new InternshipResponse(
				internship.getId(),
				internship.getStartDate(),
				internship.getEndDate(),
				internship.getActivitiesDescription(),
				new InternshipResponse.StudentResponse(
						student.getId(),
						student.getFullName(),
						student.getCareer(),
						student.getEmail(),
						student.getPhone(),
						student.getAddress()),
				new InternshipResponse.CompanyResponse(
						company.getId(),
						company.getName(),
						company.getAddress(),
						company.getPhone(),
						company.getEmail()),
				new InternshipResponse.DirectBossResponse(
						directBoss.getId(),
						directBoss.getFullName(),
						directBoss.getEmail(),
						directBoss.getPhone()),
				new InternshipResponse.ProfessorResponse(
						supervisor.getId(),
						supervisor.getFullName(),
						supervisor.getEmail(),
						supervisor.getPhone(),
						supervisor.getAddress()),
				internship.getCreatedAt(),
				internship.getUpdatedAt());
	}
}