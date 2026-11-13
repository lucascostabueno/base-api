package br.com.core.base.api.modules.setting.company.specification;

import br.com.core.base.api.common.specification.BaseSpecs;
import br.com.core.base.api.modules.setting.company.domain.Company;
import br.com.core.base.api.modules.setting.company.domain.Company_;
import br.com.core.base.api.modules.setting.company.dto.CompanySearchFilter;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.springframework.data.jpa.domain.Specification;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class CompanySpecs extends BaseSpecs {

    public static Specification<Company> byFilter(CompanySearchFilter filter) {
        return buildFullAuditSpec(
                filter,
                builder ->
                        builder.likeIgnoreCase(Company_.company, filter.company())
                                .equal(Company_.cnpj, filter.cnpj())
                                .equal(Company_.isActive, filter.isActive())
                                .equalNested(
                                        Company_.parent, Company_.publicId, filter.parentId()));
    }
}
