package com.practigest.entity;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.DiscriminatorType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Usuario
@Entity
@Table(name = "users", uniqueConstraints = @UniqueConstraint(name = "uk_users_login_identifier", columnNames = "login_identifier"))
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "user_type", discriminatorType = DiscriminatorType.STRING, length = 20)
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public abstract class User {

	// Datos del usuario
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "login_identifier", length = 50, nullable = false)
	private String loginIdentifier;

	@Column(name = "password_hash", length = 255, nullable = false)
	private String passwordHash;

	@Column(name = "full_name", length = 120, nullable = false)
	private String fullName;

	// Correo del usuario
	@Email(message = "El correo no tiene un formato válido")
	@Column(length = 150, nullable = false)
	private String email;

	// Teléfono de 9 dígitos
	@Pattern(regexp = "\\d{9}", message = "El teléfono debe tener 9 dígitos")
	@Column(length = 30, nullable = false)
	private String phone;

	@Column(length = 255, nullable = false)
	private String address;

	@Column(nullable = false)
	private boolean enabled;

	@OneToMany(mappedBy = "actor")
	private List<AuditRecord> auditRecords = new ArrayList<>();

	// Constructor
	protected User(String loginIdentifier, String passwordHash, String fullName, String email, String phone,
			String address, boolean enabled) {
		this.loginIdentifier = loginIdentifier;
		this.passwordHash = passwordHash;
		this.fullName = fullName;
		this.email = email;
		this.phone = phone;
		this.address = address;
		this.enabled = enabled;
	}

	public abstract UserType getUserType();
}
