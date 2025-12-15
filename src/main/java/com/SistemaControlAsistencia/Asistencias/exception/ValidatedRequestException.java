package com.SistemaControlAsistencia.Asistencias.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value = HttpStatus.ACCEPTED)
public class ValidatedRequestException extends RuntimeException {
    public ValidatedRequestException(String message) {
        super(message);
    }
    public ValidatedRequestException(String message, Throwable cause) {
        super(message, cause);
    }
}
