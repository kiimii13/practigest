package com.practigest.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.practigest.entity.AuditRecord;

public interface AuditRecordRepository extends JpaRepository<AuditRecord, Long> {
}
