package br.com.core.base.api.modules.setting.user.specification;

import br.com.core.base.api.modules.setting.user.domain.User;
import br.com.core.base.api.modules.setting.user.domain.User_;
import br.com.core.base.api.modules.setting.user.dto.UserSearchFilter;
import jakarta.persistence.criteria.Predicate;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

import static br.com.core.base.api.common.specification.SpecUtils.containsIgnoreCase;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class UserSpecs {
    public static Specification<User> byFilter(UserSearchFilter filter) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (filter.id() != null) {
                predicates.add(cb.equal(root.get(User_.publicId), filter.id()));
            }

            if (StringUtils.hasText(filter.username())) {
                predicates.add(
                        cb.like(cb.lower(root.get(User_.username)), containsIgnoreCase(filter.username())));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
