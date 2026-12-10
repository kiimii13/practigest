package com.practigest.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.practigest.entity.Company;

// Repositorio de empresas
public interface CompanyRepository extends JpaRepository<Company, Long> {
}
