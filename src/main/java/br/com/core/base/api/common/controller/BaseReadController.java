package br.com.core.base.api.common.controller;

import br.com.core.base.api.common.dto.IdentifiableDTO;
import br.com.core.base.api.common.repository.BaseRepository;
import br.com.core.base.api.common.service.BaseReadService;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;
import java.util.UUID;

import static br.com.core.base.api.common.constant.SecurityConstants.*;

public abstract class BaseReadController<T, RequestDTO, FilterDTO, ResponseDTO extends IdentifiableDTO, R extends BaseRepository<T, ?>> {

    protected final BaseReadService<T, RequestDTO, FilterDTO, ResponseDTO, R> readService;
    private final String resourceName;

    protected BaseReadController(
            BaseReadService<T, RequestDTO, FilterDTO, ResponseDTO, R> readService,
            String resourceName) {
        this.readService = readService;
        this.resourceName = resourceName.toUpperCase();
    }

    public String getAuthorityView() {
        return this.resourceName + SUFFIX_VIEW;
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority(this.getAuthorityView())")
    public ResponseEntity<ResponseDTO> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(readService.findById(id));
    }

    @GetMapping
    @PreAuthorize("hasAuthority(this.getAuthorityView())")
    public ResponseEntity<Page<ResponseDTO>> searchPaged(@ParameterObject FilterDTO filter,
                                                         @ParameterObject Pageable pageable) {
        return ResponseEntity.ok(readService.searchPaged(filter, pageable));
    }

    @GetMapping("/all")
    @PreAuthorize("hasAuthority(this.getAuthorityView())")
    public ResponseEntity<List<ResponseDTO>> searchAll(@ParameterObject FilterDTO filter) {
        return ResponseEntity.ok(readService.search(filter));
    }
}