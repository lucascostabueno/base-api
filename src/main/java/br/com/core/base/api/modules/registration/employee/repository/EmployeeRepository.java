package br.com.core.base.api.modules.registration.employee.repository;

import br.com.core.base.api.common.repository.BaseRepository;
import br.com.core.base.api.modules.registration.employee.domain.Employee;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface EmployeeRepository extends BaseRepository<Employee, UUID> {

  boolean existsByTenantIdAndCpf(UUID tenantId, String cpf);

  boolean existsByTenantIdAndEmail(UUID tenantId, String email);

  boolean existsByTenantIdAndCpfAndIdNot(UUID tenantId, String cpf, UUID id);

  boolean existsByTenantIdAndEmailAndIdNot(UUID tenantId, String email, UUID id);
}
