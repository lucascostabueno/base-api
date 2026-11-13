package br.com.core.base.api.modules.setting.company.mapper;

import br.com.core.base.api.common.mapper.BaseMapper;
import br.com.core.base.api.modules.setting.company.domain.Company;
import br.com.core.base.api.modules.setting.company.domain.CompanyAddress;
import br.com.core.base.api.modules.setting.company.dto.CompanyAddressRequest;
import br.com.core.base.api.modules.setting.company.dto.CompanyRequest;
import br.com.core.base.api.modules.setting.company.dto.CompanyResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring", uses = CompanyAddressMapper.class)
public interface CompanyMapper extends BaseMapper<Company, CompanyRequest, CompanyResponse> {

    @Override
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "publicId", ignore = true)
    @Mapping(target = "active", constant = "true")
    @Mapping(target = "parentId", ignore = true)
    @Mapping(target = "parent", ignore = true)
    Company toEntity(CompanyRequest request);

    @Override
    @Mapping(target = "id", source = "publicId")
    @Mapping(target = "isActive", source = "active")
    @Mapping(target = "parentId", source = "parent.publicId")
    @Mapping(target = "address", ignore = true)
    CompanyResponse toResponse(Company entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "publicId", ignore = true)
    @Mapping(target = "company", ignore = true)
    CompanyAddress toAddressEntity(CompanyAddressRequest request);

    @Override
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "publicId", ignore = true)
    @Mapping(target = "parentId", ignore = true)
    @Mapping(target = "parent", ignore = true)
    @Mapping(target = "active", ignore = true)
    void updateEntity(CompanyRequest request, @MappingTarget Company entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "publicId", ignore = true)
    @Mapping(target = "company", ignore = true)
    void updateAddressEntity(CompanyAddressRequest request, @MappingTarget CompanyAddress entity);

    @Mapping(target = "id", source = "company.publicId")
    @Mapping(target = "company", source = "company.company")
    @Mapping(target = "corporateName", source = "company.corporateName")
    @Mapping(target = "cnpj", source = "company.cnpj")
    @Mapping(target = "isActive", source = "company.active")
    @Mapping(target = "parentId", source = "company.parent.publicId")
    @Mapping(target = "address", source = "address")
    CompanyResponse toResponseWithAddress(Company company, CompanyAddress address);
}
