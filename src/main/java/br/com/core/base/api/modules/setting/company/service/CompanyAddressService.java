package br.com.core.base.api.modules.setting.company.service;

import br.com.core.base.api.common.service.BaseReadService;
import br.com.core.base.api.modules.setting.company.domain.CompanyAddress;
import br.com.core.base.api.modules.setting.company.dto.CompanyAddressRequest;
import br.com.core.base.api.modules.setting.company.dto.CompanyAddressResponse;
import br.com.core.base.api.modules.setting.company.dto.CompanyAddressSearchFilter;
import br.com.core.base.api.modules.setting.company.mapper.CompanyAddressMapper;
import br.com.core.base.api.modules.setting.company.repository.CompanyAddressRepository;
import br.com.core.base.api.modules.setting.company.specification.CompanyAddressSpecs;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class CompanyAddressService extends
    BaseReadService<CompanyAddress, UUID, CompanyAddressRequest, CompanyAddressSearchFilter, CompanyAddressResponse, CompanyAddressRepository> {

  public CompanyAddressService(CompanyAddressRepository repository, CompanyAddressMapper mapper) {
    super(repository, mapper);
  }

  @Override
  protected Specification<CompanyAddress> buildSpecification(CompanyAddressSearchFilter filter) {
    return CompanyAddressSpecs.byFilter(filter);
  }
}
