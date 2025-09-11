package com.example.auth;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@ActiveProfiles("test")
@TestPropertySource(locations = "classpath:application-test.yml")
class TodolistAppApplicationTests {

	@Test
	void contextLoads() {
		// Test that the application context loads successfully
	}

	@Test
	void testApplicationStarts() {
		// Test that the application can start without errors
	}
}
