package br.com.core.base.api.modules.setting.company.repository;

import br.com.core.base.api.modules.setting.company.domain.AuthCompany;
import org.springframework.data.repository.Repository;

import java.util.List;
import java.util.UUID;

public interface AuthCompanyRepository extends Repository<AuthCompany, UUID> {

  List<AuthCompany> findAllByParentId(UUID parentId);
}
