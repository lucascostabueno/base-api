package br.com.core.base.api.common.service;

import static br.com.core.base.api.common.constant.MessageConstants.MSG_RESOURCE_NOT_FOUND;

import br.com.core.base.api.common.exception.ResourceNotFoundException;
import br.com.core.base.api.common.mapper.BaseMapper;
import br.com.core.base.api.common.repository.BaseRepository;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Function;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.transaction.annotation.Transactional;

public abstract class BaseReadService<
        T, RequestDTO, FilterDTO, ResponseDTO, R extends BaseRepository<T, ?>> {

    protected final R repository;
    protected final BaseMapper<T, RequestDTO, ResponseDTO> mapper;
    protected final Function<FilterDTO, Specification<T>> specBuilder;

    protected BaseReadService(
            R repository,
            BaseMapper<T, RequestDTO, ResponseDTO> mapper,
            Function<FilterDTO, Specification<T>> specBuilder) {
        this.repository = repository;
        this.mapper = mapper;
        this.specBuilder = Objects.requireNonNull(specBuilder);
    }

    public T findEntityById(UUID id) {
        return repository
                .findByPublicId(id)
                .orElseThrow(() -> new ResourceNotFoundException(MSG_RESOURCE_NOT_FOUND));
    }

    protected List<T> searchEntities(FilterDTO filter) {
        return repository.findAll(specBuilder.apply(filter));
    }

    protected Page<T> searchPagedEntities(FilterDTO filter, Pageable pageable) {
        return repository.findAll(specBuilder.apply(filter), pageable);
    }

    @Transactional(readOnly = true)
    public ResponseDTO findById(UUID id) {
        T entity = findEntityById(id);
        return mapper.toResponse(entity);
    }

    @Transactional(readOnly = true)
    public List<ResponseDTO> search(FilterDTO filter) {
        return searchEntities(filter).stream().map(mapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public Page<ResponseDTO> searchPaged(FilterDTO filter, Pageable pageable) {
        return searchPagedEntities(filter, pageable).map(mapper::toResponse);
    }
}
