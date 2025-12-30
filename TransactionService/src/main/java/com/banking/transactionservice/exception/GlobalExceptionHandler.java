package com.banking.transactionservice.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import javax.security.auth.login.AccountNotFoundException;
import java.time.LocalDateTime;
import java.util.stream.Collectors;

@ControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {
    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    private ResponseEntity<ErrorMessage> buildError(HttpStatus status, String message, String description) {
        ErrorMessage err = new ErrorMessage(
                status.value(),
                LocalDateTime.now(),
                message,
                description
        );
        return new ResponseEntity<>(err, status);
    }


    @ExceptionHandler(AccountNotFoundException.class)
    public ResponseEntity<ErrorMessage> handleAccountNotFound(AccountNotFoundException ex) {
        logger.warn("Account not found: {}", ex.getMessage());
        return buildError(HttpStatus.NOT_FOUND, ex.getMessage(), "Account does not exist");
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorMessage> handleIllegalArgument(IllegalArgumentException ex, WebRequest request) {
        logger.warn("Bad request: {}", ex.getMessage());
        return buildError(HttpStatus.BAD_REQUEST, ex.getMessage(), request.getDescription(false));
    }

    @ExceptionHandler(ExternalServiceException.class)
    public ResponseEntity<ErrorMessage> handleExternalService(ExternalServiceException ex) {
        logger.error("External service failure", ex);
        return buildError(HttpStatus.SERVICE_UNAVAILABLE, ex.getMessage(), "Dependent service is unavailable");
    }

    @ExceptionHandler(TransactionException.class)
    public ResponseEntity<ErrorMessage> handleTransactionException(TransactionException ex) {
        logger.error("Transaction failure", ex);
        return buildError(HttpStatus.SERVICE_UNAVAILABLE, ex.getMessage(), "Transaction service failed");
    }


    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        String errors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining("; "));

        logger.warn("Validation failed: {}", errors);
        ErrorMessage err = new ErrorMessage(HttpStatus.BAD_REQUEST.value(), LocalDateTime.now(), "Validation failed", errors);
        return new ResponseEntity<>(err, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorMessage> handleAll(Exception ex, WebRequest request) {
        logger.error("Unexpected error", ex);
        return buildError(HttpStatus.INTERNAL_SERVER_ERROR, "Internal server error", request.getDescription(false));
    }
}

