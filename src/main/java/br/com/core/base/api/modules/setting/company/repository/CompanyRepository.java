package br.com.core.base.api.modules.setting.company.repository;

import br.com.core.base.api.common.repository.BaseRepository;
import br.com.core.base.api.modules.setting.company.domain.Company;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface CompanyRepository extends BaseRepository<Company, Long> {
}
