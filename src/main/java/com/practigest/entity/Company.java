package com.practigest.entity;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Empresa
@Entity
@Table(name = "companies")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Company {

	// Datos de la empresa
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(length = 150, nullable = false)
	private String name;

	@Column(length = 255, nullable = false)
	private String address;

	// Teléfono de 9 dígitos
	@Pattern(regexp = "\\d{9}", message = "El teléfono debe tener 9 dígitos")
	@Column(length = 30, nullable = false)
	private String phone;

	// Correo de la empresa
	@Email(message = "El correo no tiene un formato válido")
	@Column(length = 150, nullable = false)
	private String email;

	@OneToMany(mappedBy = "company")
	private List<DirectBoss> directBosses = new ArrayList<>();

	@OneToMany(mappedBy = "company")
	private List<Internship> internships = new ArrayList<>();

	// Constructor
	public Company(String name, String address, String phone, String email) {
		this.name = name;
		this.address = address;
		this.phone = phone;
		this.email = email;
	}
}
