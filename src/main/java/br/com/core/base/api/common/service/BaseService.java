package br.com.core.base.api.common.service;

import br.com.core.base.api.common.mapper.BaseMapper;
import br.com.core.base.api.common.repository.BaseRepository;
import java.util.UUID;
import java.util.function.Function;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.transaction.annotation.Transactional;

public abstract class BaseService<
                T, RequestDTO, FilterDTO, ResponseDTO, R extends BaseRepository<T, ?>>
        extends BaseReadService<T, RequestDTO, FilterDTO, ResponseDTO, R> {

    protected BaseService(
            R repository,
            BaseMapper<T, RequestDTO, ResponseDTO> mapper,
            Function<FilterDTO, Specification<T>> specBuilder) {
        super(repository, mapper, specBuilder);
    }

    protected void validateCreate(RequestDTO request) {}

    protected void beforeCreate(RequestDTO request, T entity) {}

    protected void afterCreate(T entity, ResponseDTO response) {}

    protected void validateUpdate(UUID id, RequestDTO request, T entity) {}

    protected void beforeUpdate(UUID id, RequestDTO request, T entity) {}

    protected void afterUpdate(T entity, ResponseDTO response) {}

    protected void validateDelete(UUID id, T entity) {}

    protected void beforeDelete(T entity) {}

    protected void afterDelete(UUID id) {}

    @Transactional
    public ResponseDTO create(RequestDTO request) {
        validateCreate(request);

        T entity = mapper.toEntity(request);
        beforeCreate(request, entity);

        T savedEntity = repository.save(entity);
        ResponseDTO response = mapper.toResponse(savedEntity);

        afterCreate(savedEntity, response);
        return response;
    }

    @Transactional
    public ResponseDTO update(UUID id, RequestDTO request) {
        T entity = findEntityById(id);

        validateUpdate(id, request, entity);
        beforeUpdate(id, request, entity);

        mapper.updateEntity(request, entity);
        T updatedEntity = repository.save(entity);
        ResponseDTO response = mapper.toResponse(updatedEntity);

        afterUpdate(updatedEntity, response);
        return response;
    }

    @Transactional
    public void delete(UUID id) {
        T entity = findEntityById(id);

        validateDelete(id, entity);
        beforeDelete(entity);

        repository.delete(entity);
        afterDelete(id);
    }
}
