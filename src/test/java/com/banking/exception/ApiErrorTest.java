package com.banking.exception;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("ApiError Tests")
class ApiErrorTest {

    @Test
    @DisplayName("Should create ApiError with message and status")
    void testApiErrorConstructor() {
        // Act
        ApiError error = new ApiError("Test error message", 400);

        // Assert
        assertEquals("Test error message", error.getMessage());
        assertEquals(400, error.getStatus());
    }

    @Test
    @DisplayName("Should handle null message")
    void testApiErrorNullMessage() {
        // Act
        ApiError error = new ApiError(null, 500);

        // Assert
        assertNull(error.getMessage());
        assertEquals(500, error.getStatus());
    }

    @Test
    @DisplayName("Should handle empty message")
    void testApiErrorEmptyMessage() {
        // Act
        ApiError error = new ApiError("", 400);

        // Assert
        assertEquals("", error.getMessage());
        assertEquals(400, error.getStatus());
    }

    @Test
    @DisplayName("Should handle various HTTP status codes")
    void testApiErrorVariousStatusCodes() {
        // Act
        ApiError badRequest = new ApiError("Bad Request", 400);
        ApiError notFound = new ApiError("Not Found", 404);
        ApiError internalError = new ApiError("Internal Server Error", 500);

        // Assert
        assertEquals(400, badRequest.getStatus());
        assertEquals(404, notFound.getStatus());
        assertEquals(500, internalError.getStatus());
    }

    @Test
    @DisplayName("Should handle long error messages")
    void testApiErrorLongMessage() {
        // Arrange
        String longMessage = "This is a very long error message that contains multiple validation errors: " +
                            "Field 1 is invalid, Field 2 is missing, Field 3 contains invalid data";

        // Act
        ApiError error = new ApiError(longMessage, 400);

        // Assert
        assertEquals(longMessage, error.getMessage());
    }

    @Test
    @DisplayName("Should handle special characters in message")
    void testApiErrorSpecialCharacters() {
        // Arrange
        String messageWithSpecialChars = "Error: @#$%^&*()_+-=[]{}|;':\",./<>?";

        // Act
        ApiError error = new ApiError(messageWithSpecialChars, 400);

        // Assert
        assertEquals(messageWithSpecialChars, error.getMessage());
    }
}

