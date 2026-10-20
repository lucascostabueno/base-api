package br.com.core.base.api.common.service;

import br.com.core.base.api.common.exception.ResourceNotFoundException;
import br.com.core.base.api.common.mapper.BaseMapper;
import br.com.core.base.api.common.repository.BaseRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.transaction.annotation.Transactional;

import java.io.Serializable;
import java.util.List;

import static br.com.core.base.api.common.constant.MessageConstants.*;

public abstract class BaseReadService<T, ID extends Serializable, RequestDTO, FilterDTO, ResponseDTO, R extends BaseRepository<T, ID>> {

  protected R repository;
  protected final BaseMapper<T, RequestDTO, ResponseDTO> mapper;

  protected BaseReadService(R repository, BaseMapper<T, RequestDTO, ResponseDTO> mapper) {
    this.repository = repository;
    this.mapper = mapper;
  }

  protected Specification buildSpecification(FilterDTO filter) {
    return (root, query, cb) -> cb.conjunction();
  }

  public T findEntityById(ID id) {
    return repository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException(MSG_RESOURCE_NOT_FOUND));
  }

  protected List<T> searchEntities(FilterDTO filter) {
    Specification<T> spec = buildSpecification(filter);
    return repository.findAll(spec);
  }

  protected Page<T> searchPagedEntities(FilterDTO filter, Pageable pageable) {
    Specification<T> spec = buildSpecification(filter);
    return repository.findAll(spec, pageable);
  }

  @Transactional(readOnly = true)
  public ResponseDTO findById(ID id) {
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
