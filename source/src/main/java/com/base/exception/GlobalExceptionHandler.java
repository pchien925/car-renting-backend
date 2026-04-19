package com.base.exception;

import com.base.constant.BaseConstant;
import com.base.dto.ApiResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.List;
import java.util.stream.Collectors;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<List<ErrorForm>>> handleValidationExceptions(MethodArgumentNotValidException ex) {
        List<ErrorForm> errors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> ErrorForm.builder()
                        .field(error.getField())
                        .message(error.getDefaultMessage())
                        .build())
                .collect(Collectors.toList());

        ApiResponse<List<ErrorForm>> response = new ApiResponse<>();
        response.setCode(ErrorCode.ERROR_VALIDATION);
        response.setResult(false);
        response.setMessage("Validation failed");
        response.setData(errors);

        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler({
            MethodArgumentTypeMismatchException.class,
            MissingServletRequestParameterException.class,
            HttpRequestMethodNotSupportedException.class
    })
    public ResponseEntity<ApiResponse<String>> handleBadRequestSystem(Exception ex) {
        ApiResponse<String> response = new ApiResponse<>();
        response.setCode(ErrorCode.ERROR_BAD_REQUEST);
        response.setResult(false);
        response.setMessage("Invalid request: " + ex.getMessage());
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiResponse<String>> handleHttpMessageNotReadable(HttpMessageNotReadableException ex) {
        ApiResponse<String> response = new ApiResponse<>();
        response.setCode(ErrorCode.ERROR_BAD_REQUEST);
        response.setResult(false);

        String message = "Malformed JSON request or invalid data format";

        if (ex.getCause() instanceof com.fasterxml.jackson.databind.exc.InvalidFormatException) {
            com.fasterxml.jackson.databind.exc.InvalidFormatException ife =
                    (com.fasterxml.jackson.databind.exc.InvalidFormatException) ex.getCause();

            if (ife.getTargetType() != null &&
                    (ife.getTargetType().equals(java.util.Date.class) ||
                            ife.getTargetType().getName().contains("java.time"))) {

                message = String.format("Invalid date value '%s'. Expected format: %s",
                        ife.getValue(), BaseConstant.DATE_TIME_FORMAT);
            } else {
                message = String.format("Invalid value '%s' for type %s",
                        ife.getValue(), ife.getTargetType().getSimpleName());
            }
        } else {
            ex.getMostSpecificCause();
            message = ex.getMostSpecificCause().getMessage();
        }

        response.setMessage(message);
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ApiResponse<String>> handleNotFoundException(NotFoundException ex, WebRequest request) {
        ApiResponse<String> response = new ApiResponse<>();
        response.setCode(ex.getCode());
        response.setResult(false);
        response.setMessage(ex.getMessage());
        return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiResponse<String>> handleAccessDeniedException(AccessDeniedException ex, WebRequest request) {
        ApiResponse<String> response = new ApiResponse<>();
        response.setCode(ErrorCode.ERROR_FORBIDDEN);
        response.setResult(false);
        response.setMessage(ex.getMessage());
        return new ResponseEntity<>(response, HttpStatus.FORBIDDEN);
    }

    @ExceptionHandler(TokenException.class)
    public ResponseEntity<ApiResponse<String>> handleTokenException(TokenException ex, WebRequest request) {
        ApiResponse<String> response = new ApiResponse<>();
        response.setCode(ErrorCode.ERROR_INVALID_TOKEN);
        response.setResult(false);
        response.setMessage(ex.getMessage() != null ? ex.getMessage() : "Invalid token or token has expired");
        return new ResponseEntity<>(response, HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(UnauthorizationException.class)
    public ResponseEntity<ApiResponse<String>> handleUnauthorizationException(UnauthorizationException ex, WebRequest request) {
        ApiResponse<String> response = new ApiResponse<>();
        response.setCode(ErrorCode.ERROR_UNAUTHORIZED);
        response.setResult(false);
        response.setMessage(ex.getMessage());
        return new ResponseEntity<>(response, HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler({DataAccessException.class})
    public ResponseEntity<ApiResponse<String>> databaseError(DataAccessException ex, WebRequest request) {
        ApiResponse<String> apiMessageDto = new ApiResponse<>();
        apiMessageDto.setCode(ErrorCode.ERROR_DB_QUERY);
        apiMessageDto.setResult(false);
        apiMessageDto.setMessage("Database Error");
        return new ResponseEntity<>(apiMessageDto, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ApiResponse<String>> handleNoResourceFoundException(NoResourceFoundException ex, WebRequest request) {
        ApiResponse<String> response = new ApiResponse<>();
        response.setCode(ErrorCode.ERROR_NOT_FOUND);
        response.setResult(false);
        response.setMessage("Resource not found: " + ex.getResourcePath());
        return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler({BadRequestException.class})
    public ResponseEntity<ApiResponse<String>> badRequest(BadRequestException ex) {
        ApiResponse<String> apiMessageDto = new ApiResponse<>();
        apiMessageDto.setCode(ex.getCode());
        apiMessageDto.setResult(false);
        apiMessageDto.setMessage(ex.getMessage());
        return new ResponseEntity<>(apiMessageDto, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<String>> handleAllExceptions(Exception ex, WebRequest request) {
        ApiResponse<String> response = new ApiResponse<>();
        response.setCode(ErrorCode.ERROR_INTERNAL_SERVER);
        response.setResult(false);
        response.setMessage("An unexpected error occurred");
        log.error(ex.getMessage(), ex);
        return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
