package com.practigest.entity;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Registro de auditoría
@Entity
@Table(name = "audit_records")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AuditRecord {

	// Datos del registro de auditoría
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private AuditAction action;

	@Column(name = "entity_name", nullable = false, length = 50)
	private String entityName;

	@Column(name = "entity_id", nullable = false)
	private Long entityId;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "actor_id", nullable = false)
	private User actor;

	@Column(name = "occurred_at", nullable = false)
	private LocalDateTime occurredAt;

	@Column(nullable = false, columnDefinition = "json")
	private String changes;

	// Constructor
	public AuditRecord(AuditAction action, String entityName, Long entityId, User actor, String changes) {
		this.action = action;
		this.entityName = entityName;
		this.entityId = entityId;
		this.actor = actor;
		this.changes = changes;
	}

	@PrePersist
	void onCreate() {
		if (occurredAt == null) {
			occurredAt = LocalDateTime.now(ZoneOffset.UTC);
		}
	}
}
