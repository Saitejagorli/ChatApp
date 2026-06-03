package com.saicodes.chat_server.exceptions;

import com.saicodes.chat_server.dto.response.ErrorResponse;
import com.saicodes.chat_server.utils.Responses;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.List;

@Slf4j
@RestControllerAdvice
@RequiredArgsConstructor
public class GlobalExceptionHandler {

    private final Responses responses;

    @ExceptionHandler(UserAlreadyExistsException.class)
    public ResponseEntity<ErrorResponse<Void>> handleUserAlreadyExistsException(UserAlreadyExistsException e) {
        return responses.buildErrorResponse(HttpStatus.CONFLICT, e.getMessage(), null);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse<List<String>>> handleValidationException(MethodArgumentNotValidException e) {

        List<String> fieldErrors = e.getFieldErrors()
                .stream()
                .map(FieldError::getDefaultMessage)
                .toList();

        return responses.buildErrorResponse(HttpStatus.BAD_REQUEST, "Validation failed", fieldErrors);
    }

    @ExceptionHandler(InvalidRefreshTokenException.class)
    public ResponseEntity<ErrorResponse<Void>> handleInvalidRefreshTokenException(InvalidRefreshTokenException e) {
        return responses.buildErrorResponse(HttpStatus.UNAUTHORIZED, e.getMessage(), null);
    }


    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ErrorResponse<Void>> handleBadCredentialsException(BadCredentialsException e) {
        return responses.buildErrorResponse(HttpStatus.UNAUTHORIZED, "Invalid credentials", null);
    }

    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<ErrorResponse<Void>> handleBadCredentialsException(ConflictException e) {
        return responses.buildErrorResponse(HttpStatus.CONFLICT, e.getMessage(), null);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse<Void>> handleHttpMethodNotSupportedException(HttpRequestMethodNotSupportedException e) {
        return responses.buildErrorResponse(HttpStatus.METHOD_NOT_ALLOWED, "Http method not supported for this endpoint", null);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponse<Void>> handleNoResourceFoundException(NoResourceFoundException e) {
        return responses.buildErrorResponse(HttpStatus.NOT_FOUND, "The request resource was not found", null);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse<Void>> handleJsonParserException(HttpMessageNotReadableException e) {
        return responses.buildErrorResponse(HttpStatus.BAD_REQUEST, "Invalid request body", null);
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ErrorResponse<Void>> handleHttpMediaTypeNotSupportedException(HttpMediaTypeNotSupportedException e) {
        return responses.buildErrorResponse(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Content type must be application/json", null);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse<Void>> handleGenericException(Exception e) {
        log.error("Unhandled exception occurred", e);
        return responses.buildErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR, "Something went wrong", null);
    }
}
