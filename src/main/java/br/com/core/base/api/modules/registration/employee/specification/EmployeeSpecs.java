package br.com.core.base.api.modules.registration.employee.specification;

import br.com.core.base.api.common.specification.BaseSpecs;
import br.com.core.base.api.modules.registration.employee.domain.Employee;
import br.com.core.base.api.modules.registration.employee.domain.Employee_;
import br.com.core.base.api.modules.registration.employee.dto.EmployeeSearchFilter;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.springframework.data.jpa.domain.Specification;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class EmployeeSpecs extends BaseSpecs {

    public static Specification<Employee> byFilter(EmployeeSearchFilter filter) {
        return buildFullAuditSpec(
                filter,
                builder ->
                        builder.equal(Employee_.cpf, filter.cpf())
                                .likeIgnoreCase(Employee_.name, filter.name())
                                .likeIgnoreCase(Employee_.email, filter.email()));
    }
}
