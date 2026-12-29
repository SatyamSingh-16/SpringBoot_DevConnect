package edu.sst.campusequipmentlending.exception;

import edu.sst.campusequipmentlending.dto.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.ErrorResponseException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(LendingDeskProfileNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleLendingDeskProfileNotFound(
            LendingDeskProfileNotFoundException ex,
            HttpServletRequest request
    ) {
        return buildResponse(HttpStatus.NOT_FOUND, ex.getMessage(), request, null);
    }

    @ExceptionHandler(EquipmentItemNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleEquipmentItemNotFound(
            EquipmentItemNotFoundException ex,
            HttpServletRequest request
    ) {
        return buildResponse(HttpStatus.NOT_FOUND, ex.getMessage(), request, null);
    }

    @ExceptionHandler(DuplicateLendingDeskProfileEmailException.class)
    public ResponseEntity<ErrorResponse> handleDuplicateLendingDeskProfileEmail(
            DuplicateLendingDeskProfileEmailException ex,
            HttpServletRequest request
    ) {
        return buildResponse(HttpStatus.CONFLICT, ex.getMessage(), request, null);
    }

    @ExceptionHandler(InvalidRequestException.class)
    public ResponseEntity<ErrorResponse> handleInvalidRequest(
            InvalidRequestException ex,
            HttpServletRequest request
    ) {
        return buildResponse(HttpStatus.BAD_REQUEST, ex.getMessage(), request, null);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleBodyValidation(
            MethodArgumentNotValidException ex,
            HttpServletRequest request
    ) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
            fieldErrors.putIfAbsent(fieldError.getField(), fieldError.getDefaultMessage());
        }
        return buildResponse(HttpStatus.BAD_REQUEST, "Validation failed", request, fieldErrors);
    }

    @ExceptionHandler({ConstraintViolationException.class, HandlerMethodValidationException.class})
    public ResponseEntity<ErrorResponse> handleParameterValidation(
            Exception ex,
            HttpServletRequest request
    ) {
        Map<String, String> paramErrors = new LinkedHashMap<>();
        if (ex instanceof ConstraintViolationException cve) {
            for (ConstraintViolation<?> violation : cve.getConstraintViolations()) {
                String path = violation.getPropertyPath().toString();
                String paramName = path.contains(".") ? path.substring(path.lastIndexOf('.') + 1) : path;
                paramErrors.putIfAbsent(paramName, violation.getMessage());
            }
        } else if (ex instanceof HandlerMethodValidationException hmve) {
            hmve.getParameterValidationResults().forEach(result -> {
                String paramName = result.getMethodParameter().getParameterName();
                String key = paramName != null ? paramName : "parameter";
                result.getResolvableErrors().forEach(err ->
                        paramErrors.putIfAbsent(key, err.getDefaultMessage()));
            });
        }
        return buildResponse(HttpStatus.BAD_REQUEST, "Invalid request parameter", request, paramErrors);
    }

    @ExceptionHandler({
            HttpMessageNotReadableException.class,
            MethodArgumentTypeMismatchException.class,
            MissingServletRequestParameterException.class
    })
    public ResponseEntity<ErrorResponse> handleMalformedRequest(
            Exception ex,
            HttpServletRequest request
    ) {
        Map<String, String> errors = new LinkedHashMap<>();
        String message = "Malformed request";
        if (ex instanceof HttpMessageNotReadableException) {
            message = "Malformed or unreadable JSON request body";
        } else if (ex instanceof MethodArgumentTypeMismatchException mismatch) {
            message = "Invalid value for parameter '" + mismatch.getName() + "'";
            errors.put(mismatch.getName(), "Expected type " +
                    (mismatch.getRequiredType() != null ? mismatch.getRequiredType().getSimpleName() : "valid value"));
        } else if (ex instanceof MissingServletRequestParameterException missing) {
            message = "Missing required parameter '" + missing.getParameterName() + "'";
            errors.put(missing.getParameterName(), "Parameter is required");
        }
        return buildResponse(HttpStatus.BAD_REQUEST, message, request, errors);
    }

    @ExceptionHandler({
            HttpRequestMethodNotSupportedException.class,
            HttpMediaTypeNotSupportedException.class,
            NoResourceFoundException.class,
            ErrorResponseException.class
    })
    public ResponseEntity<ErrorResponse> handleFrameworkHttpException(
            Exception ex,
            HttpServletRequest request
    ) {
        HttpStatus status = HttpStatus.BAD_REQUEST;
        if (ex instanceof HttpRequestMethodNotSupportedException) {
            status = HttpStatus.METHOD_NOT_ALLOWED;
        } else if (ex instanceof HttpMediaTypeNotSupportedException) {
            status = HttpStatus.UNSUPPORTED_MEDIA_TYPE;
        } else if (ex instanceof NoResourceFoundException) {
            status = HttpStatus.NOT_FOUND;
        } else if (ex instanceof ErrorResponseException ere) {
            HttpStatus resolved = HttpStatus.resolve(ere.getStatusCode().value());
            if (resolved != null) {
                status = resolved;
            }
        }
        return buildResponse(status, ex.getMessage(), request, null);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> catchAll(
            Exception ex,
            HttpServletRequest request
    ) {
        log.error("Unhandled exception on {} {}", request.getMethod(), request.getRequestURI(), ex);
        return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, "Internal server error", request, null);
    }

    private ResponseEntity<ErrorResponse> buildResponse(
            HttpStatus status,
            String message,
            HttpServletRequest request,
            Map<String, String> errors
    ) {
        ErrorResponse body = new ErrorResponse(
                status.value(),
                message,
                request.getRequestURI(),
                errors != null ? errors : new LinkedHashMap<>()
        );
        return ResponseEntity.status(status).body(body);
    }
}
