package com.SistemaControlAsistencia.Asistencias.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.servlet.resource.NoResourceFoundException; // IMPORTANTE
import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

    private HttpStatus getStatus(Throwable ex) {
        ResponseStatus status = ex.getClass().getAnnotation(ResponseStatus.class);
        if (status != null) {
            return status.value();
        }
        return HttpStatus.INTERNAL_SERVER_ERROR; 
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ExceptionDto> handleNoResourceFoundException(NoResourceFoundException ex, HttpServletRequest request) {
        HttpStatus status = HttpStatus.NOT_FOUND;
        ExceptionDto dto = ExceptionDto.builder()
            .hora(LocalDateTime.now().format(FORMATTER))
            .mensaje("Recurso estático no encontrado: " + ex.getResourcePath())
            .url(request.getRequestURI())
            .codeStatus(status.value())
            .build();
        log.warn("NoResourceFoundException: {}", ex.getMessage());
        return ResponseEntity.status(status).body(dto);
    }

    @ExceptionHandler({
        BadRequestException.class,
        ResourceNotFoundException.class,
        ResourceUnAuthorizedException.class,
        ValidatedRequestException.class,
        RuntimeCustomException.class
    })
    public ResponseEntity<ExceptionDto> handleCustomExceptions(RuntimeException ex, HttpServletRequest request) {
        HttpStatus status = getStatus(ex);
        if (ex instanceof ValidatedRequestException) status = HttpStatus.CONFLICT; 
        else if (ex instanceof ResourceNotFoundException) status = HttpStatus.NOT_FOUND; 
        else if (ex instanceof BadRequestException) status = HttpStatus.BAD_REQUEST; 
        
        ExceptionDto dto = ExceptionDto.builder()
            .hora(LocalDateTime.now().format(FORMATTER))
            .mensaje(ex.getMessage())
            .url(request.getRequestURI())
            .codeStatus(status.value())
            .build();

        log.error(ex.getClass().getSimpleName() + ": ", ex);
        return ResponseEntity.status(status).body(dto);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ExceptionDto> handleValidationException(MethodArgumentNotValidException ex, HttpServletRequest request) {
        HttpStatus status = HttpStatus.BAD_REQUEST;
        String mensaje = ex.getBindingResult().getAllErrors().stream()
            .map(error -> (error instanceof FieldError fe) ? fe.getField() + ": " + fe.getDefaultMessage() : error.getDefaultMessage())
            .collect(Collectors.joining(", "));

        ExceptionDto dto = ExceptionDto.builder()
            .hora(LocalDateTime.now().format(FORMATTER))
            .mensaje(mensaje)
            .url(request.getRequestURI())
            .codeStatus(status.value())
            .build();

        log.error("ValidationException: {}", mensaje);
        return ResponseEntity.status(status).body(dto);
    }
    
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ExceptionDto> handleGenericInternalError(Exception ex, HttpServletRequest request) {
        HttpStatus status = HttpStatus.INTERNAL_SERVER_ERROR; 
        ExceptionDto dto = ExceptionDto.builder()
            .hora(LocalDateTime.now().format(FORMATTER))
            .mensaje("Error Interno del Servidor: " + ex.getMessage()) 
            .url(request.getRequestURI())
            .codeStatus(status.value())
            .build();

        log.error("INTERNAL SERVER ERROR (" + ex.getClass().getSimpleName() + "): ", ex);
        return ResponseEntity.status(status).body(dto);
    }
}
