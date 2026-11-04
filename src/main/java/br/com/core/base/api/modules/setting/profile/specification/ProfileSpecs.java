package br.com.core.base.api.modules.setting.profile.specification;

import br.com.core.base.api.modules.setting.profile.domain.Profile_;
import br.com.core.base.api.modules.setting.profile.dto.ProfileSearchFilter;
import br.com.core.base.api.modules.setting.profile.domain.Profile;
import jakarta.persistence.criteria.Predicate;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

import static br.com.core.base.api.common.specification.SpecUtils.*;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class ProfileSpecs {
    public static Specification<Profile> byFilter(ProfileSearchFilter filter) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (filter.id() != null) {
                predicates.add(cb.equal(root.get(Profile_.publicId), filter.id()));
            }

            if (StringUtils.hasText(filter.name())) {
                predicates
                        .add(cb.like(cb.lower(root.get(Profile_.name)), containsIgnoreCase(filter.name())));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
