package com.practigest.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.mongodb.test.autoconfigure.DataMongoTest;
import org.springframework.test.context.ActiveProfiles;

import com.practigest.mongodb.ActivityEvent;
import com.practigest.mongodb.ActivityEventRepository;

@DataMongoTest
@ActiveProfiles("mongodb")
@EnabledIfEnvironmentVariable(named = "MONGODB_URI", matches = ".+")
class MongoDemoIntegrationTest {

	@Autowired
	private ActivityEventRepository repository;

	@Test
	void storesAndReadsIndependentActivityEvent() {
		String id = UUID.randomUUID().toString();
		Instant occurredAt = Instant.now();
		repository.save(new ActivityEvent(id, "mongodb-demo", occurredAt));

		ActivityEvent persisted = repository.findById(id).orElseThrow();

		assertNotNull(persisted);
		assertEquals("mongodb-demo", persisted.activity());
		assertEquals(occurredAt, persisted.occurredAt());
		repository.deleteById(id);
	}
}
