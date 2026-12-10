package com.practigest.entity;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Estudiante
@Entity
@DiscriminatorValue("STUDENT")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Student extends User {

	@Column(length = 100)
	private String career;

	@OneToMany(mappedBy = "student")
	private List<Internship> internships = new ArrayList<>();

	public Student(String loginIdentifier, String passwordHash, String fullName, String email, String phone,
			String address, boolean enabled, String career) {
		super(loginIdentifier, passwordHash, fullName, email, phone, address, enabled);
		this.career = career;
	}

	// Constructor
	@Override
	public UserType getUserType() {
		return UserType.STUDENT;
	}
}
