package br.com.core.base.api.modules.setting.company.repository;

import br.com.core.base.api.common.repository.BaseRepository;
import br.com.core.base.api.modules.setting.company.domain.CompanyAddress;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface CompanyAddressRepository extends BaseRepository<CompanyAddress, UUID> {
  Optional<CompanyAddress> findByCompanyId(UUID companyId);
}
