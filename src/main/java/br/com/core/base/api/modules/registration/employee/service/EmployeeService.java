package br.com.core.base.api.modules.registration.employee.service;

import static br.com.core.base.api.common.constant.MessageConstants.*;

import br.com.core.base.api.common.exception.ResourceAlreadyExistsException;
import br.com.core.base.api.common.exception.ResourceNotFoundException;
import br.com.core.base.api.common.multitenancy.TenantContext;
import br.com.core.base.api.common.service.BaseService;
import br.com.core.base.api.modules.registration.employee.domain.Employee;
import br.com.core.base.api.modules.registration.employee.dto.EmployeeRequest;
import br.com.core.base.api.modules.registration.employee.dto.EmployeeResponse;
import br.com.core.base.api.modules.registration.employee.dto.EmployeeSearchFilter;
import br.com.core.base.api.modules.registration.employee.mapper.EmployeeMapper;
import br.com.core.base.api.modules.registration.employee.repository.EmployeeRepository;
import br.com.core.base.api.modules.registration.employee.specification.EmployeeSpecs;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class EmployeeService
        extends BaseService<
                Employee,
                EmployeeRequest,
                EmployeeSearchFilter,
                EmployeeResponse,
                EmployeeRepository> {

    public EmployeeService(EmployeeRepository repository, EmployeeMapper mapper) {
        super(repository, mapper, EmployeeSpecs::byFilter);
    }

    public Employee requireByPublicIdAndTenant(UUID publicId, Long tenantId) {
        return Optional.of(findEntityById(publicId))
                .filter(employee -> employee.belongsTo(tenantId))
                .orElseThrow(() -> new ResourceNotFoundException(MSG_EMPLOYEE_NOT_FOUND));
    }

    @Override
    protected void validateCreate(EmployeeRequest request) {
        Long tenantId = TenantContext.requireWriteTenantId();
        if (repository.existsByTenantIdAndCpf(tenantId, request.cpf())) {
            throw new ResourceAlreadyExistsException(MSG_CPF_ALREADY_EXISTS);
        }
        if (repository.existsByTenantIdAndEmail(tenantId, request.email())) {
            throw new ResourceAlreadyExistsException(MSG_EMAIL_ALREADY_EXISTS);
        }
    }

    @Override
    protected void validateUpdate(UUID id, EmployeeRequest request, Employee entity) {
        if (repository.existsByTenantIdAndCpfAndPublicIdNot(
                entity.getTenantId(), request.cpf(), id)) {
            throw new ResourceAlreadyExistsException(MSG_CPF_ALREADY_EXISTS);
        }
        if (repository.existsByTenantIdAndEmailAndPublicIdNot(
                entity.getTenantId(), request.email(), id)) {
            throw new ResourceAlreadyExistsException(MSG_EMAIL_ALREADY_EXISTS);
        }
    }
}
