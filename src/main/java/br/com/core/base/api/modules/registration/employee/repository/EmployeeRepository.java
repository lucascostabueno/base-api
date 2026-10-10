package br.com.core.base.api.modules.registration.employee.repository;

import br.com.core.base.api.common.repository.BaseRepository;
import br.com.core.base.api.modules.registration.employee.domain.Employee;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface EmployeeRepository extends BaseRepository<Employee, UUID> {

  boolean existsByCpf(String cpf);

  boolean existsByEmail(String email);

  boolean existsByCpfAndIdNot(String cpf, UUID id);

  boolean existsByEmailAndIdNot(String email, UUID id);
}
