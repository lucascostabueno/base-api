package br.com.core.base.api.modules.setting.company.mapper;

import br.com.core.base.api.common.mapper.BaseMapper;
import br.com.core.base.api.modules.setting.company.domain.Company;
import br.com.core.base.api.modules.setting.company.domain.CompanyAddress;
import br.com.core.base.api.modules.setting.company.dto.CompanyAddressRequest;
import br.com.core.base.api.modules.setting.company.dto.CompanyAddressResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface CompanyAddressMapper
        extends BaseMapper<CompanyAddress, CompanyAddressRequest, CompanyAddressResponse> {

    @Override
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "publicId", ignore = true)
    @Mapping(target = "company", ignore = true)
    CompanyAddress toEntity(CompanyAddressRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "publicId", ignore = true)
    @Mapping(target = "company", source = "company")
    CompanyAddress toEntity(CompanyAddressRequest request, Company company);

    @Override
    @Mapping(target = "id", source = "publicId")
    CompanyAddressResponse toResponse(CompanyAddress entity);

    @Override
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "publicId", ignore = true)
    @Mapping(target = "company", ignore = true)
    void updateEntity(CompanyAddressRequest request, @MappingTarget CompanyAddress entity);
}
