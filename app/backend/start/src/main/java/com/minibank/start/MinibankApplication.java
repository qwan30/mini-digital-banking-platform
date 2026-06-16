package com.minibank.start;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/**
 * Mini Digital Banking Platform — Spring Boot entrypoint.
 *
 * <p>Component scan is rooted at {@code com.minibank} so beans defined in
 * {@code controller}, {@code application}, and {@code infrastructure} modules
 * are discovered automatically.</p>
 */
@SpringBootApplication(scanBasePackages = "com.minibank")
@EntityScan(basePackages = "com.minibank.infrastructure")
@EnableJpaRepositories(basePackages = "com.minibank.infrastructure")
public class MinibankApplication {

    public static void main(String[] args) {
        SpringApplication.run(MinibankApplication.class, args);
    }
}
