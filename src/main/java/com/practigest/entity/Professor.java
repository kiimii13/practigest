package com.practigest.entity;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Profesor
@Entity
@DiscriminatorValue("PROFESSOR")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Professor extends User {

	@OneToMany(mappedBy = "supervisor")
	private List<Internship> supervisedInternships = new ArrayList<>();

	// Constructor
	public Professor(String loginIdentifier, String passwordHash, String fullName, String email, String phone,
			String address, boolean enabled) {
		super(loginIdentifier, passwordHash, fullName, email, phone, address, enabled);
	}

	@Override
	public UserType getUserType() {
		return UserType.PROFESSOR;
	}
}
