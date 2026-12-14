package com.example.demo.exceptions;

import com.example.demo.response.ExceptionResponse;
import com.fasterxml.jackson.databind.exc.MismatchedInputException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import static org.springframework.http.HttpStatus.*;

@ControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ExceptionResponse> handleResourceNotFound(ResourceNotFoundException exception) {
        ExceptionResponse error = new ExceptionResponse();
        error.setMessage(exception.getMessage());
        error.setStatus(NOT_FOUND.value());
        return new ResponseEntity<>(error,NOT_FOUND);
    }
    @ExceptionHandler(AlreadyExistsException.class)
    public ResponseEntity<ExceptionResponse> handleAlreadyExistException(AlreadyExistsException exception) {
        ExceptionResponse error = new ExceptionResponse();
        error.setMessage(exception.getMessage());
        error.setStatus(CONFLICT.value());
        return new ResponseEntity<>(error,CONFLICT);
    }
    @ExceptionHandler(DuplicateException.class)
    public ResponseEntity<ExceptionResponse> handleDuplicateException(DuplicateException exception) {
        ExceptionResponse error = new ExceptionResponse();
        error.setMessage(exception.getMessage());
        error.setStatus(CONFLICT.value());
        return new ResponseEntity<>(error,CONFLICT);
    }
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ExceptionResponse> handleDataIntegrityViolation(DataIntegrityViolationException ex) {
        ExceptionResponse error = new ExceptionResponse();
        error.setMessage(ex.getMessage());
        error.setStatus(CONFLICT.value());
        return new ResponseEntity<>(error, CONFLICT);
    }
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ExceptionResponse> handleBadCredentialsException(BadCredentialsException ex) {
        ExceptionResponse error = new ExceptionResponse();
        error.setMessage(ex.getMessage());
        error.setStatus(BAD_REQUEST.value());
        return new ResponseEntity<>(error, BAD_REQUEST);
    }
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ExceptionResponse> handleInvalidType(HttpMessageNotReadableException ex) {
        Throwable cause = ex.getCause();

        if (cause instanceof MismatchedInputException mismatchedInputException) {
            String fieldName = mismatchedInputException.getPath().get(0).getFieldName();

            String message = "القيمة المدخلة للحقل \"" + fieldName + "\" غير صحيحة. تأكد من نوع البيانات.";
            return buildResponse(HttpStatus.BAD_REQUEST, message);
        }

        return buildResponse(HttpStatus.BAD_REQUEST, "صيغة الطلب غير صحيحة أو البيانات غير قابلة للقراءة.");
    }

    private ResponseEntity<ExceptionResponse> buildResponse(HttpStatus status, String message) {
        ExceptionResponse error = new ExceptionResponse();
        error.setStatus(status.value());
        error.setMessage(message);
        return new ResponseEntity<>(error, status);
    }

}
