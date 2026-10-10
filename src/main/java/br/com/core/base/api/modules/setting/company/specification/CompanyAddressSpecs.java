package br.com.core.base.api.modules.setting.company.specification;

import br.com.core.base.api.modules.setting.company.domain.CompanyAddress;
import br.com.core.base.api.modules.setting.company.domain.CompanyAddress_;
import br.com.core.base.api.modules.setting.company.dto.CompanyAddressSearchFilter;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

public class CompanyAddressSpecs {
  public static Specification<CompanyAddress> byFilter(CompanyAddressSearchFilter filter) {
    return (root, query, cb) -> {
      List<Predicate> predicates = new ArrayList<>();

      if (filter.id() != null) {
        predicates.add(cb.equal(root.get(CompanyAddress_.id), filter.id()));
      }

      if (StringUtils.hasText(filter.zipCode())) {
        predicates.add(cb.equal(root.get(CompanyAddress_.zipCode), filter.zipCode()));
      }

      if (StringUtils.hasText(filter.city())) {
        predicates.add(cb.like(cb.lower(root.get(CompanyAddress_.city)),
            "%" + filter.city().toLowerCase() + "%"));
      }

      if (StringUtils.hasText(filter.state())) {
        predicates
            .add(cb.equal(cb.lower(root.get(CompanyAddress_.state)), filter.state().toLowerCase()));
      }

      return cb.and(predicates.toArray(new Predicate[0]));
    };
  }
}
