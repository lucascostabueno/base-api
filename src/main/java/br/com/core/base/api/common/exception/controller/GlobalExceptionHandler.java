package br.com.core.base.api.common.exception.controller;

import static br.com.core.base.api.common.constant.MessageConstants.*;

import br.com.core.base.api.common.dto.ProblemDetailResponse;
import br.com.core.base.api.common.exception.BusinessException;
import java.time.OffsetDateTime;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ProblemDetailResponse> handleBadCredentialsException(
            BadCredentialsException ex) {
        log.warn("Falha na autenticação: {}", ex.getMessage());

        ProblemDetailResponse problem =
                ProblemDetailResponse.builder()
                        .timestamp(OffsetDateTime.now())
                        .status(HttpStatus.UNAUTHORIZED.value())
                        .title(HttpStatus.UNAUTHORIZED.getReasonPhrase())
                        .detail(MSG_BAD_CREDENTIALS)
                        .build();

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(problem);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ProblemDetailResponse> handleAccessDeniedException(
            AccessDeniedException ex) {
        log.warn(LOG_ACCESS_DENIED, ex.getMessage());

        ProblemDetailResponse problem =
                ProblemDetailResponse.builder()
                        .timestamp(OffsetDateTime.now())
                        .status(HttpStatus.FORBIDDEN.value())
                        .title(HttpStatus.FORBIDDEN.getReasonPhrase())
                        .detail(MSG_ACCESS_DENIED)
                        .build();

        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(problem);
    }

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ProblemDetailResponse> handleBusinessException(BusinessException ex) {
        log.warn("Violação de regra de negócio: {}", ex.getMessage());

        ProblemDetailResponse problem =
                ProblemDetailResponse.builder()
                        .timestamp(OffsetDateTime.now())
                        .status(ex.getStatus().value())
                        .title(ex.getStatus().getReasonPhrase())
                        .detail(ex.getMessage())
                        .build();

        return ResponseEntity.status(ex.getStatus()).body(problem);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ProblemDetailResponse> handleValidationException(
            MethodArgumentNotValidException ex) {
        List<ProblemDetailResponse.FieldError> fieldErrors =
                ex.getBindingResult().getFieldErrors().stream()
                        .map(
                                error ->
                                        ProblemDetailResponse.FieldError.builder()
                                                .field(error.getField())
                                                .message(error.getDefaultMessage())
                                                .build())
                        .toList();

        ProblemDetailResponse problem =
                ProblemDetailResponse.builder()
                        .timestamp(OffsetDateTime.now())
                        .status(HttpStatus.BAD_REQUEST.value())
                        .title(HttpStatus.BAD_REQUEST.getReasonPhrase())
                        .detail(MSG_VALIDATION_ERROR)
                        .errors(fieldErrors)
                        .build();

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(problem);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ProblemDetailResponse> handleUncaughtException(Exception ex) {
        log.error("Erro interno do servidor não tratado", ex);

        ProblemDetailResponse problem =
                ProblemDetailResponse.builder()
                        .timestamp(OffsetDateTime.now())
                        .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
                        .title(HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase())
                        .detail(MSG_UNEXPECTED_ERROR)
                        .build();

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(problem);
    }
}
