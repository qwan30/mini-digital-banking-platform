package com.minibank.controller.shared.exception;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Test-only probe controller used to drive {@code GlobalExceptionHandler} mappings
 * without depending on any production controller.
 */
@RestController
@RequestMapping("/__probe")
public class ProbeController {

    private final ProbeService service;

    public ProbeController(ProbeService service) {
        this.service = service;
    }

    @PostMapping("/throw")
    public String throwIt(@Valid @RequestBody ProbeRequest req) {
        service.run(req.name());
        return "unreachable";
    }

    public interface ProbeService {
        void run(String name);
    }

    public record ProbeRequest(@NotBlank String name, @Min(0) int age) {
    }
}
