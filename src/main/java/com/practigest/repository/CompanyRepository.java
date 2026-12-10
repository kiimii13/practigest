package com.practigest.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.practigest.entity.Company;

public interface CompanyRepository extends JpaRepository<Company, Long> {
}
