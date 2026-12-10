package com.practigest.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.practigest.entity.AuditAction;
import com.practigest.entity.AuditRecord;
import com.practigest.entity.Internship;
import com.practigest.entity.User;
import com.practigest.repository.AuditRecordRepository;

// Servicio que registra la auditoría de las prácticas
@Service
public class AuditService {

	private final AuditRecordRepository auditRecordRepository;

	public AuditService(AuditRecordRepository auditRecordRepository) {
		this.auditRecordRepository = auditRecordRepository;
	}

	public void record(AuditAction action, Internship internship, User actor, List<Change> changes) {
		auditRecordRepository.save(new AuditRecord(action, "Internship", internship.getId(), actor, toJson(changes)));
	}

	private String toJson(List<Change> changes) {
		return changes.stream()
				.map(change -> "{\"field\":" + json(change.field()) + ",\"before\":" + json(change.before())
						+ ",\"after\":" + json(change.after()) + "}")
				.collect(java.util.stream.Collectors.joining(",", "[", "]"));
	}

	private String json(Object value) {
		if (value == null) {
			return "null";
		}
		if (value instanceof Number || value instanceof Boolean) {
			return value.toString();
		}
		return "\"" + value.toString()
				.replace("\\", "\\\\")
				.replace("\"", "\\\"")
				.replace("\r", "\\r")
				.replace("\n", "\\n")
				.replace("\t", "\\t") + "\"";
	}

	public record Change(String field, Object before, Object after) {
	}
}