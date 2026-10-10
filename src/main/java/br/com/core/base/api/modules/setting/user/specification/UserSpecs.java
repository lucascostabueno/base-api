package br.com.core.base.api.modules.setting.user.specification;

import br.com.core.base.api.modules.setting.user.domain.User_;
import br.com.core.base.api.modules.setting.user.dto.UserSearchFilter;
import br.com.core.base.api.modules.setting.user.domain.User;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

public class UserSpecs {
  public static Specification<User> byFilter(UserSearchFilter filter) {
    return (root, query, cb) -> {
      List<Predicate> predicates = new ArrayList<>();

      if (filter.id() != null) {
        predicates.add(cb.equal(root.get(User_.id), filter.id()));
      }

      if (StringUtils.hasText(filter.username())) {
        predicates.add(cb.like(cb.lower(root.get(User_.username)),
            "%" + filter.username().toLowerCase() + "%"));
      }

      return cb.and(predicates.toArray(new Predicate[0]));
    };
  }
}
