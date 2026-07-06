package com.banking.exception;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("GlobalExceptionHandler Tests")
class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler exceptionHandler;

    @BeforeEach
    void setUp() {
        exceptionHandler = new GlobalExceptionHandler();
    }

    @Test
    @DisplayName("Should handle generic exception")
    void testHandleGenericException() {
        // Arrange
        Exception ex = new RuntimeException("Unexpected error");

        // Act
        ResponseEntity<ApiError> response = exceptionHandler.handleGenericException(ex);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("Internal server error", response.getBody().getMessage());
        assertEquals(500, response.getBody().getStatus());
    }

    @Test
    @DisplayName("Should handle null pointer exception")
    void testHandleNullPointerException() {
        // Arrange
        Exception ex = new NullPointerException("Null value encountered");

        // Act
        ResponseEntity<ApiError> response = exceptionHandler.handleGenericException(ex);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals(500, response.getBody().getStatus());
    }

    @Test
    @DisplayName("Should handle illegal argument exception")
    void testHandleIllegalArgumentException() {
        // Arrange
        Exception ex = new IllegalArgumentException("Invalid argument");

        // Act
        ResponseEntity<ApiError> response = exceptionHandler.handleGenericException(ex);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("Internal server error", response.getBody().getMessage());
    }

    @Test
    @DisplayName("Response entity should have correct HTTP status for errors")
    void testResponseEntityHttpStatus() {
        // Arrange
        Exception ex = new Exception("Test exception");

        // Act
        ResponseEntity<ApiError> response = exceptionHandler.handleGenericException(ex);

        // Assert
        assertTrue(response.getStatusCode().is5xxServerError());
        assertEquals(500, response.getStatusCode().value());
    }

    @Test
    @DisplayName("Should create consistent error responses")
    void testConsistentErrorResponse() {
        // Arrange
        Exception ex1 = new RuntimeException("Error 1");
        Exception ex2 = new RuntimeException("Error 2");

        // Act
        ResponseEntity<ApiError> response1 = exceptionHandler.handleGenericException(ex1);
        ResponseEntity<ApiError> response2 = exceptionHandler.handleGenericException(ex2);

        // Assert
        assertEquals(response1.getStatusCode(), response2.getStatusCode());
        assertEquals(response1.getBody().getStatus(), response2.getBody().getStatus());
    }
}


