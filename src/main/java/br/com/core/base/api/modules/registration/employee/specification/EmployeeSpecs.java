package br.com.core.base.api.modules.registration.employee.specification;

import br.com.core.base.api.modules.registration.employee.domain.Employee_;
import br.com.core.base.api.modules.registration.employee.dto.EmployeeSearchFilter;
import br.com.core.base.api.modules.registration.employee.domain.Employee;
import jakarta.persistence.criteria.Predicate;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

import static br.com.core.base.api.common.specification.SpecUtils.*;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class EmployeeSpecs {
    public static Specification<Employee> byFilter(EmployeeSearchFilter filter) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (filter.id() != null) {
                predicates.add(cb.equal(root.get(Employee_.publicId), filter.id()));
            }

            if (StringUtils.hasText(filter.cpf())) {
                predicates.add(cb.equal(root.get(Employee_.cpf), filter.cpf()));
            }

            if (StringUtils.hasText(filter.name())) {
                predicates
                        .add(cb.like(cb.lower(root.get(Employee_.name)), containsIgnoreCase(filter.name())));
            }

            if (StringUtils.hasText(filter.email())) {
                predicates
                        .add(cb.like(cb.lower(root.get(Employee_.email)), containsIgnoreCase(filter.email())));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
