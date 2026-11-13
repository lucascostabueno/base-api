package br.com.core.base.api.common.dto;

import java.time.LocalDateTime;

public interface BaseFullAuditFilter extends BaseCreateAuditFilter {
    LocalDateTime updatedAtFrom();

    LocalDateTime updatedAtTo();
}
