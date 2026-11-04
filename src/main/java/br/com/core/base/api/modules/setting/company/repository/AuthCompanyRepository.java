package br.com.core.base.api.modules.setting.company.repository;

import br.com.core.base.api.modules.setting.company.domain.AuthCompany;
import org.springframework.data.repository.Repository;

import java.util.List;

public interface AuthCompanyRepository extends Repository<AuthCompany, Long> {

  List<AuthCompany> findAllByParentId(Long parentId);
}
