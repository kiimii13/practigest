package com.practigest.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.practigest.entity.DirectBoss;

// Repositorio de directos responsables
public interface DirectBossRepository extends JpaRepository<DirectBoss, Long> {
}
