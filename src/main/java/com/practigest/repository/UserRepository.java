package com.practigest.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.practigest.entity.User;

// Repositorio de usuarios
public interface UserRepository extends JpaRepository<User, Long> {

	Optional<User> findByLoginIdentifier(String loginIdentifier);
}
