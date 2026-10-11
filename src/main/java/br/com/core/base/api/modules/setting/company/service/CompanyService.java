package br.com.core.base.api.modules.setting.company.service;

import br.com.core.base.api.common.service.BaseService;
import br.com.core.base.api.modules.setting.company.domain.Company;
import br.com.core.base.api.modules.setting.company.domain.CompanyAddress;
import br.com.core.base.api.modules.setting.company.dto.CompanyRequest;
import br.com.core.base.api.modules.setting.company.dto.CompanyResponse;
import br.com.core.base.api.modules.setting.company.dto.CompanySearchFilter;
import br.com.core.base.api.modules.setting.company.mapper.CompanyMapper;
import br.com.core.base.api.modules.setting.company.repository.CompanyAddressRepository;
import br.com.core.base.api.modules.setting.company.repository.CompanyRepository;
import br.com.core.base.api.modules.setting.company.specification.CompanySpecs;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static br.com.core.base.api.common.constant.MessageConstants.*;

@Service
public class CompanyService extends
    BaseService<Company, UUID, CompanyRequest, CompanySearchFilter, CompanyResponse, CompanyRepository> {

  private final CompanyAddressRepository addressRepository;
  private final CompanyMapper companyMapper;

  public CompanyService(CompanyRepository repository, CompanyMapper mapper,
      CompanyAddressRepository addressRepository) {
    super(repository, mapper);
    this.addressRepository = addressRepository;
    this.companyMapper = mapper;
  }

  @Override
  protected Specification<Company> buildSpecification(CompanySearchFilter filter) {
    return CompanySpecs.byFilter(filter);
  }

  @Override
  @Transactional
  public CompanyResponse create(CompanyRequest request) {
    Company company = mapper.toEntity(request);
    Company savedCompany = repository.save(company);

    CompanyAddress address = companyMapper.toAddressEntity(request.address());
    address.setCompany(savedCompany);
    CompanyAddress savedAddress = addressRepository.save(address);

    return companyMapper.toResponseWithAddress(savedCompany, savedAddress);
  }

  @Override
  @Transactional
  public CompanyResponse update(UUID id, CompanyRequest request) {
    Company company = findEntityById(id);

    mapper.updateEntity(request, company);
    Company updatedCompany = repository.save(company);

    CompanyAddress address = addressRepository.findByCompanyId(id).orElseGet(() -> {
      CompanyAddress newAddress = new CompanyAddress();
      newAddress.setCompany(updatedCompany);
      return newAddress;
    });
    companyMapper.updateAddressEntity(request.address(), address);
    CompanyAddress updatedAddress = addressRepository.save(address);

    return companyMapper.toResponseWithAddress(updatedCompany, updatedAddress);
  }

  @Override
  @Transactional
  public void delete(UUID id) {
    if (!repository.existsById(id))
      throw new RuntimeException(MSG_RESOURCE_NOT_FOUND);

    addressRepository.findByCompanyId(id).ifPresent(addressRepository::delete);
    repository.deleteById(id);
  }
}
