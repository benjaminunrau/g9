package py.una.crm.common.error;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

import py.una.crm.client.ClientNotFoundException;
import py.una.crm.inquiry.InquiryNotFoundException;
import py.una.crm.property.PropertyNotFoundException;
import py.una.crm.user.AgentNotFoundException;
import py.una.crm.user.EmailAlreadyUsedException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(AuthenticationException.class)
    ResponseEntity<ApiErrorResponse> handleAuthenticationFailure(
            HttpServletRequest request) {
        return errorResponse(
                HttpStatus.UNAUTHORIZED,
                "Invalid email or password",
                request,
                Map.of());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ApiErrorResponse> handleValidation(
            MethodArgumentNotValidException exception,
            HttpServletRequest request) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        exception.getBindingResult().getFieldErrors().forEach(error ->
                fieldErrors.putIfAbsent(error.getField(), error.getDefaultMessage()));
        exception.getBindingResult().getGlobalErrors().forEach(error ->
                fieldErrors.putIfAbsent("request", error.getDefaultMessage()));
        return errorResponse(
                HttpStatus.BAD_REQUEST,
                "Request validation failed",
                request,
                fieldErrors);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    ResponseEntity<ApiErrorResponse> handleUnreadableRequest(HttpServletRequest request) {
        return errorResponse(
                HttpStatus.BAD_REQUEST,
                "Request body is malformed or contains an unsupported value",
                request,
                Map.of());
    }

    @ExceptionHandler(PropertyNotFoundException.class)
    ResponseEntity<ApiErrorResponse> handlePropertyNotFound(
            PropertyNotFoundException exception,
            HttpServletRequest request) {
        return errorResponse(HttpStatus.NOT_FOUND, exception.getMessage(), request, Map.of());
    }

    @ExceptionHandler(ClientNotFoundException.class)
    ResponseEntity<ApiErrorResponse> handleClientNotFound(
            ClientNotFoundException exception,
            HttpServletRequest request) {
        return errorResponse(HttpStatus.NOT_FOUND, exception.getMessage(), request, Map.of());
    }

    @ExceptionHandler(InquiryNotFoundException.class)
    ResponseEntity<ApiErrorResponse> handleInquiryNotFound(
            InquiryNotFoundException exception,
            HttpServletRequest request) {
        return errorResponse(HttpStatus.NOT_FOUND, exception.getMessage(), request, Map.of());
    }

    @ExceptionHandler(AgentNotFoundException.class)
    ResponseEntity<ApiErrorResponse> handleAgentNotFound(
            AgentNotFoundException exception,
            HttpServletRequest request) {
        return errorResponse(HttpStatus.NOT_FOUND, exception.getMessage(), request, Map.of());
    }

    @ExceptionHandler(EmailAlreadyUsedException.class)
    ResponseEntity<ApiErrorResponse> handleEmailAlreadyUsed(
            EmailAlreadyUsedException exception,
            HttpServletRequest request) {
        return errorResponse(HttpStatus.CONFLICT, exception.getMessage(), request, Map.of("email", "Email already registered"));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    ResponseEntity<ApiErrorResponse> handleDataConflict(HttpServletRequest request) {
        return errorResponse(
                HttpStatus.CONFLICT,
                "The operation conflicts with related data",
                request,
                Map.of());
    }

    private ResponseEntity<ApiErrorResponse> errorResponse(
            HttpStatus status,
            String message,
            HttpServletRequest request,
            Map<String, String> fieldErrors) {
        ApiErrorResponse body = new ApiErrorResponse(
                status.value(),
                status.getReasonPhrase(),
                message,
                request.getRequestURI(),
                Instant.now(),
                fieldErrors);
        return ResponseEntity.status(status).body(body);
    }
}
