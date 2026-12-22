package org.amro.gift.auth.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.amro.gift.auth.model.dto.ErrorResponse;
import org.amro.gift.auth.model.dto.ValidationErrorResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler exceptionHandler;

    @Mock
    private HttpServletRequest request;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        exceptionHandler = new GlobalExceptionHandler();

        when(request.getRequestURI())
                .thenReturn("/api/users/1");
    }

    @Test
    void shouldHandleResourceNotFoundException() {

        ResourceNotFoundException ex =
                new ResourceNotFoundException("User not found");

        ResponseEntity<ErrorResponse> response =
                exceptionHandler.handleResourceNotFound(ex, request);

        assertEquals(HttpStatus.NOT_FOUND,
                response.getStatusCode());

        assert response.getBody() != null;
        assertEquals("User not found",
                response.getBody().message());
    }

    @Test
    void shouldHandleUserAlreadyExistsException() {

        UserAlreadyExistsException ex =
                new UserAlreadyExistsException("User already exists");

        ResponseEntity<ErrorResponse> response =
                exceptionHandler.handleUserAlreadyExists(ex, request);

        assertEquals(HttpStatus.CONFLICT,
                response.getStatusCode());

        assert response.getBody() != null;
        assertEquals("User already exists",
                response.getBody().message());
    }

    @Test
    void shouldHandleInternalServerErrorException() {

        InternalServerErrorException ex =
                new InternalServerErrorException("Internal Error");

        ResponseEntity<ErrorResponse> response =
                exceptionHandler.handleUserAlreadyExists(ex, request);

        assertEquals(HttpStatus.CONFLICT,
                response.getStatusCode());

        assert response.getBody() != null;
        assertEquals("Internal Error",
                response.getBody().message());
    }

    @Test
    void shouldHandleConflictException() {

        ConflictException ex =
                new ConflictException("Conflict");

        ResponseEntity<ErrorResponse> response =
                exceptionHandler.conflictException(ex, request);

        assertEquals(HttpStatus.CONFLICT,
                response.getStatusCode());

        assert response.getBody() != null;
        assertEquals("Conflict",
                response.getBody().message());
    }

    @Test
    void shouldHandleUnauthorizedException() {

        UnauthorizedException ex =
                new UnauthorizedException("Unauthorized");

        ResponseEntity<ErrorResponse> response =
                exceptionHandler.unauthorizedException(ex, request);

        assertEquals(HttpStatus.UNAUTHORIZED,
                response.getStatusCode());

        assert response.getBody() != null;
        assertEquals("Unauthorized",
                response.getBody().message());
    }

    @Test
    void shouldHandleBadRequestException() {

        BadRequestException ex =
                new BadRequestException("Bad Request");

        ResponseEntity<ErrorResponse> response =
                exceptionHandler.badRequestException(ex, request);

        assertEquals(HttpStatus.BAD_REQUEST,
                response.getStatusCode());

        assert response.getBody() != null;
        assertEquals("Bad Request",
                response.getBody().message());
    }

    @Test
    void shouldHandleAccessDeniedException() {

        AccessDeniedException ex =
                new AccessDeniedException("Access Denied");

        ResponseEntity<ErrorResponse> response =
                exceptionHandler.accessDeniedException(ex, request);

        assertEquals(HttpStatus.FORBIDDEN,
                response.getStatusCode());

        assert response.getBody() != null;
        assertEquals("Access Denied",
                response.getBody().message());
    }

    @Test
    void shouldHandleValidationException() {

        BeanPropertyBindingResult bindingResult =
                new BeanPropertyBindingResult(new Object(), "object");

        bindingResult.addError(
                new FieldError(
                        "object",
                        "username",
                        "Username is required"
                )
        );

        MethodArgumentNotValidException ex =
                new MethodArgumentNotValidException(
                        null,
                        bindingResult
                );

        ResponseEntity<ValidationErrorResponse> response =
                exceptionHandler.handleValidationException(ex);

        assertEquals(HttpStatus.BAD_REQUEST,
                response.getStatusCode());

        assert response.getBody() != null;
        assertTrue(
                response.getBody()
                        .errors()
                        .containsKey("username")
        );

        assertEquals(
                List.of("Username is required"),
                response.getBody()
                        .errors()
                        .get("username")
        );
    }
}