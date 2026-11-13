package br.com.core.base.api.modules.setting.profile.specification;

import br.com.core.base.api.common.specification.BaseSpecs;
import br.com.core.base.api.modules.setting.profile.domain.Profile;
import br.com.core.base.api.modules.setting.profile.domain.Profile_;
import br.com.core.base.api.modules.setting.profile.dto.ProfileSearchFilter;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.springframework.data.jpa.domain.Specification;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ProfileSpecs extends BaseSpecs {

    public static Specification<Profile> byFilter(ProfileSearchFilter filter) {
        return buildFullAuditSpec(
                filter, builder -> builder.likeIgnoreCase(Profile_.name, filter.name()));
    }
}
