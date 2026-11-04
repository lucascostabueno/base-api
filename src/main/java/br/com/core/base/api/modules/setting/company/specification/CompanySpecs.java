package br.com.core.base.api.modules.setting.company.specification;

import br.com.core.base.api.modules.setting.company.domain.Company;
import br.com.core.base.api.modules.setting.company.domain.Company_;
import br.com.core.base.api.modules.setting.company.dto.CompanySearchFilter;
import jakarta.persistence.criteria.Predicate;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

import static br.com.core.base.api.common.specification.SpecUtils.containsIgnoreCase;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class CompanySpecs {
    public static Specification<Company> byFilter(CompanySearchFilter filter) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (filter.id() != null) {
                predicates.add(cb.equal(root.get(Company_.publicId), filter.id()));
            }

            if (StringUtils.hasText(filter.company())) {
                predicates.add(
                        cb.like(cb.lower(root.get(Company_.company)), containsIgnoreCase(filter.company())));
            }

            if (StringUtils.hasText(filter.cnpj())) {
                predicates.add(cb.equal(root.get(Company_.cnpj), filter.cnpj()));
            }

            if (filter.isActive() != null) {
                predicates.add(cb.equal(root.get(Company_.isActive), filter.isActive()));
            }

            if (filter.parentId() != null) {
                predicates.add(cb.equal(root.get(Company_.parent).get(Company_.publicId), filter.parentId()));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
