package br.com.core.base.api.modules.setting.company.repository;

import br.com.core.base.api.common.repository.BaseRepository;
import br.com.core.base.api.modules.setting.company.domain.CompanyAddress;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public interface CompanyAddressRepository extends BaseRepository<CompanyAddress, Long> {
    Optional<CompanyAddress> findByCompanyId(Long companyId);
}
