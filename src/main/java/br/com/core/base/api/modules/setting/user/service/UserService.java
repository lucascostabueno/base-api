package br.com.core.base.api.modules.setting.user.service;

import br.com.core.base.api.common.exception.ResourceNotFoundException;
import br.com.core.base.api.common.exception.TenantAccessDeniedException;
import br.com.core.base.api.common.multitenancy.TenantAccessLevel;
import br.com.core.base.api.common.multitenancy.TenantContext;
import br.com.core.base.api.common.multitenancy.TenantScope;
import br.com.core.base.api.common.multitenancy.UserType;
import br.com.core.base.api.common.service.BaseService;
import br.com.core.base.api.modules.registration.employee.repository.EmployeeRepository;
import br.com.core.base.api.modules.setting.company.service.CompanyHierarchyService;
import br.com.core.base.api.modules.setting.profile.repository.ProfileRepository;
import br.com.core.base.api.modules.setting.user.domain.User;
import br.com.core.base.api.modules.setting.user.dto.UserRequest;
import br.com.core.base.api.modules.setting.user.dto.UserResponse;
import br.com.core.base.api.modules.setting.user.dto.UserSearchFilter;
import br.com.core.base.api.modules.setting.user.mapper.UserMapper;
import br.com.core.base.api.modules.setting.user.repository.UserRepository;
import br.com.core.base.api.modules.setting.user.specification.UserSpecs;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.UUID;

import static br.com.core.base.api.common.constant.MessageConstants.*;

@Service
public class UserService
        extends BaseService<User, UserRequest, UserSearchFilter, UserResponse, UserRepository> {

    private final PasswordEncoder passwordEncoder;
    private final ProfileRepository profileRepository;
    private final EmployeeRepository employeeRepository;
    private final CompanyHierarchyService companyHierarchyService;

    public UserService(UserRepository repository, UserMapper mapper, PasswordEncoder passwordEncoder,
                       ProfileRepository profileRepository, EmployeeRepository employeeRepository,
                       CompanyHierarchyService companyHierarchyService) {
        super(repository, mapper);
        this.passwordEncoder = passwordEncoder;
        this.profileRepository = profileRepository;
        this.employeeRepository = employeeRepository;
        this.companyHierarchyService = companyHierarchyService;
    }

    @Override
    protected Specification<User> buildSpecification(UserSearchFilter filter) {
        return UserSpecs.byFilter(filter);
    }

    @Override
    protected void validateCreate(UserRequest request) {
        validateUserType(request.userType(), TenantContext.requireWriteTenantId());
    }

    @Override
    protected void validateUpdate(UUID id, UserRequest request, User entity) {
        requirePrivilegeOver(entity.getUserType());
        validateUserType(request.userType(), entity.getTenantId());
    }

    @Override
    protected void validateDelete(UUID id, User entity) {
        requirePrivilegeOver(entity.getUserType());
    }

    @Override
    protected void beforeCreate(UserRequest request, User entity) {
        entity.setPassword(passwordEncoder.encode(request.password()));
        assignProfileAndEmployee(entity, TenantContext.requireWriteTenantId(), request.profile(),
                request.employeeId());
    }

    @Override
    protected void beforeUpdate(UUID id, UserRequest request, User entity) {
        if (request.password() != null && !request.password().isBlank()) {
            entity.setPassword(passwordEncoder.encode(request.password()));
        }
        assignProfileAndEmployee(entity, entity.getTenantId(), request.profile(), request.employeeId());
    }

    private void validateUserType(UserType requestedType, Long targetTenantId) {
        boolean allowed = switch (requestedType.getAccessLevel()) {
            case ROOT -> TenantContext.require() instanceof TenantScope.Global;
            case MATRIX, BRANCH -> requestedType
                    .getAccessLevel() == companyHierarchyService.resolveAccessLevel(targetTenantId);
        };

        if (!allowed)
            throw new TenantAccessDeniedException(MSG_USER_TYPE_NOT_ALLOWED);
    }

    private static void requirePrivilegeOver(UserType targetUserType) {
        if (targetUserType.getAccessLevel() == TenantAccessLevel.ROOT
                && !(TenantContext.require() instanceof TenantScope.Global))
            throw new TenantAccessDeniedException(MSG_GLOBAL_USER_PROTECTED);
    }

    private void assignProfileAndEmployee(User entity, Long tenantId, UUID profileId, UUID employeeId) {
        entity.setProfile(
                profileRepository.findByPublicId(profileId).filter(profile -> profile.belongsTo(tenantId))
                        .orElseThrow(() -> new ResourceNotFoundException(MSG_PROFILE_NOT_FOUND)));

        entity.setEmployee(
                employeeRepository.findByPublicId(employeeId).filter(employee -> employee.belongsTo(tenantId))
                        .orElseThrow(() -> new ResourceNotFoundException(MSG_EMPLOYEE_NOT_FOUND)));
    }
}
