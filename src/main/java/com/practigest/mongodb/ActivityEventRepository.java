package com.practigest.mongodb;

import org.springframework.data.mongodb.repository.MongoRepository;

// Repositorio de MongoDB para los eventos de actividad.
public interface ActivityEventRepository extends MongoRepository<ActivityEvent, String> {
}
