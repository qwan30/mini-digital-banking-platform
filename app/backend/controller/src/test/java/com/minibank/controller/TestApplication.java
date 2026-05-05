package com.minibank.controller;

import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;

/**
 * Minimal {@code @SpringBootConfiguration} for slice tests in the controller module.
 *
 * <p>The real {@code MinibankApplication} lives in the {@code start} module which the
 * controller module does not depend on. Spring Boot's slice test machinery
 * ({@code @WebMvcTest}, etc.) walks the package hierarchy looking for a single
 * {@code @SpringBootConfiguration}; this class satisfies that requirement for tests.</p>
 */
@SpringBootConfiguration
@EnableAutoConfiguration
public class TestApplication {
}
