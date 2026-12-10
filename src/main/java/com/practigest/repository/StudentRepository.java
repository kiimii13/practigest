package com.practigest.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.practigest.entity.Student;

// Repositorio de estudiantes
public interface StudentRepository extends JpaRepository<Student, Long> {
}
