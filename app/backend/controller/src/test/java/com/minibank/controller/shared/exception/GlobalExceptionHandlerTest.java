package com.minibank.controller.shared.exception;

import com.minibank.controller.shared.exception.ProbeController.ProbeService;
import com.minibank.domain.shared.error.BusinessRuleException;
import com.minibank.domain.shared.error.ConflictException;
import com.minibank.domain.shared.error.ErrorCode;
import com.minibank.domain.shared.error.ForbiddenException;
import com.minibank.domain.shared.error.NotFoundException;
import com.minibank.domain.shared.error.ValidationException;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(
    classes = {
        com.minibank.controller.TestApplication.class,
        ProbeController.class,
        GlobalExceptionHandler.class
    },
    properties = {
        "spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration"
    })
@AutoConfigureMockMvc
class GlobalExceptionHandlerTest {

    @Autowired
    MockMvc mvc;

    @MockBean
    ProbeService probeService;

    @Test
    void validationExceptionMaps400() throws Exception {
        Mockito.doThrow(new ValidationException("bad input"))
            .when(probeService).run(ArgumentMatchers.anyString());
        mvc.perform(post("/__probe/throw").contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"abc\",\"age\":1}"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.error.code").value("VALIDATION_ERROR"))
            .andExpect(jsonPath("$.error.message").value("bad input"));
    }

    @Test
    void notFoundExceptionMaps404() throws Exception {
        Mockito.doThrow(new NotFoundException("missing"))
            .when(probeService).run(ArgumentMatchers.anyString());
        mvc.perform(post("/__probe/throw").contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"abc\",\"age\":1}"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.error.code").value("NOT_FOUND"));
    }

    @Test
    void forbiddenExceptionMaps403() throws Exception {
        Mockito.doThrow(new ForbiddenException("nope"))
            .when(probeService).run(ArgumentMatchers.anyString());
        mvc.perform(post("/__probe/throw").contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"abc\",\"age\":1}"))
            .andExpect(status().isForbidden())
            .andExpect(jsonPath("$.error.code").value("FORBIDDEN"));
    }

    @Test
    void conflictExceptionMaps409() throws Exception {
        Mockito.doThrow(new ConflictException("dup"))
            .when(probeService).run(ArgumentMatchers.anyString());
        mvc.perform(post("/__probe/throw").contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"abc\",\"age\":1}"))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.error.code").value("DUPLICATE_EMAIL"));
    }

    @Test
    void businessRuleExceptionMapsViaErrorCode() throws Exception {
        Mockito.doThrow(new BusinessRuleException(ErrorCode.INSUFFICIENT_BALANCE, "low"))
            .when(probeService).run(ArgumentMatchers.anyString());
        mvc.perform(post("/__probe/throw").contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"abc\",\"age\":1}"))
            .andExpect(status().isUnprocessableEntity())
            .andExpect(jsonPath("$.error.code").value("INSUFFICIENT_BALANCE"));
    }

    @Test
    void methodArgumentNotValidMaps400WithFieldDetails() throws Exception {
        mvc.perform(post("/__probe/throw").contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"\",\"age\":-1}"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.error.code").value("VALIDATION_ERROR"))
            .andExpect(jsonPath("$.error.details").isArray())
            .andExpect(jsonPath("$.error.details.length()").value(2));
    }

    @Test
    void unhandledExceptionMaps500() throws Exception {
        Mockito.doThrow(new RuntimeException("boom"))
            .when(probeService).run(ArgumentMatchers.anyString());
        mvc.perform(post("/__probe/throw").contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"abc\",\"age\":1}"))
            .andExpect(status().isInternalServerError())
            .andExpect(jsonPath("$.error.code").value("INTERNAL_ERROR"));
    }
}
