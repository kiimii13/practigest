package com.practigest.entity;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Directo responsable
@Entity
@Table(name = "direct_bosses")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class DirectBoss {

	// Datos del directo responsable
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "full_name", length = 120, nullable = false)
	private String fullName;

	// Correo del directo responsable
	@Email(message = "El correo no tiene un formato válido")
	@Column(length = 150, nullable = false)
	private String email;

	// Teléfono de 9 dígitos
	@Pattern(regexp = "\\d{9}", message = "El teléfono debe tener 9 dígitos")
	@Column(length = 30, nullable = false)
	private String phone;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "company_id", nullable = false)
	private Company company;

	@OneToMany(mappedBy = "directBoss")
	private List<Internship> internships = new ArrayList<>();

	// Constructor
	public DirectBoss(String fullName, String email, String phone, Company company) {
		this.fullName = fullName;
		this.email = email;
		this.phone = phone;
		this.company = company;
	}
}
