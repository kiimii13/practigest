package com.practigest.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.practigest.entity.AuditRecord;

// Repositorio de registros de auditoría
public interface AuditRecordRepository extends JpaRepository<AuditRecord, Long> {
}
