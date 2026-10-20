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

@Mapper(componentModel = "spring")
public interface CompanyMapper extends BaseMapper<Company, CompanyRequest, CompanyResponse> {

  @Override
  @Mapping(target = "id", ignore = true)
  @Mapping(target = "active", constant = "true")
  @Mapping(target = "parentId", ignore = true)
  Company toEntity(CompanyRequest request);

  @Mapping(target = "id", ignore = true)
  @Mapping(target = "company", ignore = true)
  CompanyAddress toAddressEntity(CompanyAddressRequest request);

  @Override
  @Mapping(target = "id", ignore = true)
  @Mapping(target = "parentId", ignore = true)
  void updateEntity(CompanyRequest request, @MappingTarget Company entity);

  @Mapping(target = "id", ignore = true)
  @Mapping(target = "company", ignore = true)
  void updateAddressEntity(CompanyAddressRequest request, @MappingTarget CompanyAddress entity);

  @Mapping(target = "id", source = "company.id")
  @Mapping(target = "company", source = "company.company")
  @Mapping(target = "corporateName", source = "company.corporateName")
  @Mapping(target = "cnpj", source = "company.cnpj")
  @Mapping(target = "isActive", source = "company.active")
  @Mapping(target = "parentId", source = "company.parentId")
  @Mapping(target = "address", source = "address")
  CompanyResponse toResponseWithAddress(Company company, CompanyAddress address);
}
