package br.com.core.base.api.modules.setting.company.service;

import br.com.core.base.api.common.exception.ResourceNotFoundException;
import br.com.core.base.api.common.multitenancy.TenantAccessLevel;
import br.com.core.base.api.common.multitenancy.TenantDirectory;
import br.com.core.base.api.common.multitenancy.TenantNode;
import br.com.core.base.api.modules.setting.company.domain.AuthCompany;
import br.com.core.base.api.modules.setting.company.domain.Company;
import br.com.core.base.api.modules.setting.company.repository.AuthCompanyRepository;
import br.com.core.base.api.modules.setting.company.repository.CompanyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import static br.com.core.base.api.common.constant.MessageConstants.MSG_RESOURCE_NOT_FOUND;
import static br.com.core.base.api.config.cache.CacheConstants.TENANT_BRANCHES;

@Service
@RequiredArgsConstructor
public class CompanyHierarchyService implements TenantDirectory {

    private final CompanyRepository repository;
    private final AuthCompanyRepository authCompanyRepository;

    @Override
    @Transactional(readOnly = true)
    public Optional<TenantNode> findVisible(UUID tenantPublicId) {
        return repository.findByPublicId(tenantPublicId).map(
                company -> new TenantNode(company.getId(), Optional.ofNullable(company.getParentId())));
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(cacheNames = TENANT_BRANCHES, key = "#matrixId")
    public Set<Long> findBranchIds(Long matrixId) {
        return authCompanyRepository.findAllByParentId(matrixId).stream().map(AuthCompany::getId)
                .collect(Collectors.toCollection(HashSet::new));
    }

    @CacheEvict(cacheNames = TENANT_BRANCHES, key = "#matrixId")
    public void evictBranchIds(Long matrixId) {
    }

    @Transactional(readOnly = true)
    public Optional<Long> findParentId(Long companyId) {
        return repository.findById(companyId).map(Company::getParentId);
    }

    @Transactional(readOnly = true)
    public TenantAccessLevel resolveAccessLevel(Long companyId) {
        return repository.findById(companyId)
                .map(company -> company.isBranch() ? TenantAccessLevel.BRANCH : TenantAccessLevel.MATRIX)
                .orElseThrow(() -> new ResourceNotFoundException(MSG_RESOURCE_NOT_FOUND));
    }
}