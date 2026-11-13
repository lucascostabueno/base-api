package br.com.core.base.api.common.dto;

import java.time.LocalDateTime;

public interface BaseCreateAuditFilter extends BaseFilter {
    LocalDateTime createdAtFrom();

    LocalDateTime createdAtTo();
}
