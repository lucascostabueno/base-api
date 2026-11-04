package br.com.core.base.api.modules.registration.employee.repository;

import br.com.core.base.api.common.repository.BaseRepository;
import br.com.core.base.api.modules.registration.employee.domain.Employee;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface EmployeeRepository extends BaseRepository<Employee, Long> {

    boolean existsByTenantIdAndCpf(Long tenantId, String cpf);

    boolean existsByTenantIdAndEmail(Long tenantId, String email);

    boolean existsByTenantIdAndCpfAndPublicIdNot(Long tenantId, String cpf, UUID publicId);

    boolean existsByTenantIdAndEmailAndPublicIdNot(Long tenantId, String email, UUID publicId);
}
