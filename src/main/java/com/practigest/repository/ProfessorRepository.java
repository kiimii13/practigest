package com.practigest.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.practigest.entity.Professor;

// Repositorio de profesores
public interface ProfessorRepository extends JpaRepository<Professor, Long> {
}
