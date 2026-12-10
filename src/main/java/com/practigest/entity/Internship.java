package com.practigest.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Práctica
@Entity
@Table(name = "internships")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Internship {

	// // Datos de la práctica
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "start_date", nullable = false)
	private LocalDate startDate;

	@Column(name = "end_date", nullable = false)
	private LocalDate endDate;

	@Column(name = "activities_description", nullable = false, columnDefinition = "text")
	private String activitiesDescription;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "student_id", nullable = false)
	private Student student;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "company_id", nullable = false)
	private Company company;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "direct_boss_id", nullable = false)
	private DirectBoss directBoss;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "supervisor_id", nullable = false)
	private Professor supervisor;

	@Column(name = "created_at", nullable = false)
	private LocalDateTime createdAt;

	@Column(name = "updated_at", nullable = false)
	private LocalDateTime updatedAt;

	// Constructor
	public Internship(LocalDate startDate, LocalDate endDate, String activitiesDescription, Student student,
			Company company, DirectBoss directBoss, Professor supervisor) {
		this.startDate = startDate;
		this.endDate = endDate;
		this.activitiesDescription = activitiesDescription;
		this.student = student;
		this.company = company;
		this.directBoss = directBoss;
		this.supervisor = supervisor;
	}

	@PrePersist
	void onCreate() {
		LocalDateTime now = LocalDateTime.now();
		createdAt = now;
		updatedAt = now;
	}

	@PreUpdate
	void onUpdate() {
		updatedAt = LocalDateTime.now();
	}
}
