package org.example.practice;

import org.example.practice.DTO.ApiErrorResponse;
import org.example.practice.exception.GlobalExceptionHandler;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;

import static org.assertj.core.api.Assertions.assertThat;

class GlobalExceptionHandlerUnitTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void shouldSanitizeUnexpectedServerExceptions() {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/students/1");
        RuntimeException sensitiveException = new RuntimeException("jdbc:mysql://localhost:3306 secret=12345 SQL syntax error");

        ResponseEntity<ApiErrorResponse> response = handler.handleGenericException(sensitiveException, request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getStatus()).isEqualTo(500);
        assertThat(response.getBody().getMessage()).isEqualTo("An unexpected internal error occurred");
        assertThat(response.getBody().getMessage()).doesNotContain("jdbc:mysql", "secret", "SQL");
        assertThat(response.getBody().getPath()).isEqualTo("/api/students/1");
    }
}
