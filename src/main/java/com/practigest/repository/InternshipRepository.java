package com.practigest.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.practigest.entity.Internship;

// Repositorio de prácticas
public interface InternshipRepository extends JpaRepository<Internship, Long> {

	List<Internship> findByStudent_Id(Long studentId);
}
