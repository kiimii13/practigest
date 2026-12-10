package com.practigest.mongodb;

import java.time.Instant;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

// Documento de MongoDB para registrar eventos de actividad (base no relacional)
@Document("activity_events")
public record ActivityEvent(
		@Id String id,
		String activity,
		Instant occurredAt) {
}
