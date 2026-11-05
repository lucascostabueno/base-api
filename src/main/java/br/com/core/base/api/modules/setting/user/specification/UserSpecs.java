package br.com.core.base.api.modules.setting.user.specification;

import br.com.core.base.api.common.specification.BaseSpecs;
import br.com.core.base.api.modules.setting.user.domain.User;
import br.com.core.base.api.modules.setting.user.domain.User_;
import br.com.core.base.api.modules.setting.user.dto.UserSearchFilter;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.springframework.data.jpa.domain.Specification;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class UserSpecs extends BaseSpecs {

    public static Specification<User> byFilter(UserSearchFilter filter) {
        return buildFullAuditSpec(filter, builder -> builder
                .likeIgnoreCase(User_.username, filter.username())
        );
    }
}
