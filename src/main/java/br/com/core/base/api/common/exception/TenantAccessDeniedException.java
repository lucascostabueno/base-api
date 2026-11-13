package br.com.core.base.api.common.exception;

import org.springframework.http.HttpStatus;

public class TenantAccessDeniedException extends BusinessException {
    public TenantAccessDeniedException(String message) {
        super(message, HttpStatus.FORBIDDEN);
    }
}
