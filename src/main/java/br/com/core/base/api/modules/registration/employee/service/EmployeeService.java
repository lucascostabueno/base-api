package br.com.core.base.api.modules.registration.employee.service;

import br.com.core.base.api.common.service.BaseService;
import br.com.core.base.api.modules.registration.employee.domain.Employee;
import br.com.core.base.api.modules.registration.employee.dto.EmployeeRequest;
import br.com.core.base.api.modules.registration.employee.dto.EmployeeResponse;
import br.com.core.base.api.modules.registration.employee.dto.EmployeeSearchFilter;
import br.com.core.base.api.modules.registration.employee.mapper.EmployeeMapper;
import br.com.core.base.api.modules.registration.employee.repository.EmployeeRepository;
import br.com.core.base.api.modules.registration.employee.specification.EmployeeSpecs;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.UUID;

import static br.com.core.base.api.common.constant.MessageConstants.*;

@Service
public class EmployeeService extends
    BaseService<Employee, UUID, EmployeeRequest, EmployeeSearchFilter, EmployeeResponse, EmployeeRepository> {

  public EmployeeService(EmployeeRepository repository, EmployeeMapper mapper) {
    super(repository, mapper);
  }

  @Override
  protected Specification<Employee> buildSpecification(EmployeeSearchFilter filter) {
    return EmployeeSpecs.byFilter(filter);
  }

  @Override
  protected void validateCreate(EmployeeRequest request) {
    if (repository.existsByCpf(request.cpf())) {
      throw new RuntimeException(MSG_CPF_ALREADY_EXISTS);
    }
    if (repository.existsByEmail(request.email())) {
      throw new RuntimeException(MSG_EMAIL_ALREADY_EXISTS);
    }
  }

  @Override
  protected void validateUpdate(UUID id, EmployeeRequest request, Employee entity) {
    if (repository.existsByCpfAndIdNot(request.cpf(), id)) {
      throw new RuntimeException(MSG_CPF_ALREADY_EXISTS);
    }
    if (repository.existsByEmailAndIdNot(request.email(), id)) {
      throw new RuntimeException(MSG_EMAIL_ALREADY_EXISTS);
    }
  }
}
