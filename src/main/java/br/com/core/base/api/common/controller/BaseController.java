package br.com.core.base.api.common.controller;

import static br.com.core.base.api.common.constant.SecurityConstants.*;

import br.com.core.base.api.common.dto.IdentifiableDTO;
import br.com.core.base.api.common.repository.BaseRepository;
import br.com.core.base.api.common.service.BaseService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

public abstract class BaseController<
                T,
                RequestDTO,
                FilterDTO,
                ResponseDTO extends IdentifiableDTO,
                R extends BaseRepository<T, ?>>
        extends BaseReadController<T, RequestDTO, FilterDTO, ResponseDTO, R> {

    protected final BaseService<T, RequestDTO, FilterDTO, ResponseDTO, R> service;
    private final String resourceName;

    protected BaseController(
            BaseService<T, RequestDTO, FilterDTO, ResponseDTO, R> service, String resourceName) {
        super(service, resourceName);
        this.service = service;
        this.resourceName = resourceName.toUpperCase();
    }

    public String getAuthorityCreate() {
        return this.resourceName + SUFFIX_CREATE;
    }

    public String getAuthorityUpdate() {
        return this.resourceName + SUFFIX_UPDATE;
    }

    public String getAuthorityDelete() {
        return this.resourceName + SUFFIX_DELETE;
    }

    @PostMapping
    @PreAuthorize("hasAuthority(this.getAuthorityCreate())")
    public ResponseEntity<ResponseDTO> create(@RequestBody @Valid RequestDTO request) {
        ResponseDTO response = service.create(request);

        URI uri =
                ServletUriComponentsBuilder.fromCurrentRequest()
                        .path("/{id}")
                        .buildAndExpand(response.id())
                        .toUri();

        return ResponseEntity.created(uri).body(response);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority(this.getAuthorityUpdate())")
    public ResponseEntity<ResponseDTO> update(
            @PathVariable UUID id, @RequestBody @Valid RequestDTO request) {
        return ResponseEntity.ok(service.update(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority(this.getAuthorityDelete())")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
