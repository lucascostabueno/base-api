package br.com.core.base.api.modules.setting.company.specification;

import br.com.core.base.api.common.specification.BaseSpecs;
import br.com.core.base.api.modules.setting.company.domain.CompanyAddress;
import br.com.core.base.api.modules.setting.company.domain.CompanyAddress_;
import br.com.core.base.api.modules.setting.company.dto.CompanyAddressSearchFilter;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.springframework.data.jpa.domain.Specification;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class CompanyAddressSpecs extends BaseSpecs {

    public static Specification<CompanyAddress> byFilter(CompanyAddressSearchFilter filter) {
        return buildBaseSpec(
                filter,
                builder ->
                        builder.equal(CompanyAddress_.zipCode, filter.zipCode())
                                .likeIgnoreCase(CompanyAddress_.city, filter.city())
                                .equal(CompanyAddress_.state, filter.state()));
    }
}
