package com.practigest.mongodb;

import java.time.Instant;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("activity_events")
public record ActivityEvent(
		@Id String id,
		String activity,
		Instant occurredAt) {
}
