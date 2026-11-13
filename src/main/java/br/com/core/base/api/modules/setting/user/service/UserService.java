package br.com.core.base.api.modules.setting.user.service;

import static br.com.core.base.api.common.constant.MessageConstants.MSG_USERNAME_ALREADY_EXISTS;
import static br.com.core.base.api.common.constant.MessageConstants.MSG_USER_EMPLOYEE_ALREADY_LINKED;

import br.com.core.base.api.common.exception.ResourceAlreadyExistsException;
import br.com.core.base.api.common.multitenancy.TenantContext;
import br.com.core.base.api.common.service.BaseService;
import br.com.core.base.api.modules.registration.employee.service.EmployeeService;
import br.com.core.base.api.modules.setting.profile.service.ProfileService;
import br.com.core.base.api.modules.setting.user.domain.User;
import br.com.core.base.api.modules.setting.user.dto.UserRequest;
import br.com.core.base.api.modules.setting.user.dto.UserResponse;
import br.com.core.base.api.modules.setting.user.dto.UserSearchFilter;
import br.com.core.base.api.modules.setting.user.mapper.UserMapper;
import br.com.core.base.api.modules.setting.user.repository.UserRepository;
import br.com.core.base.api.modules.setting.user.specification.UserSpecs;
import java.util.UUID;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class UserService
        extends BaseService<User, UserRequest, UserSearchFilter, UserResponse, UserRepository> {

    private final PasswordEncoder passwordEncoder;
    private final ProfileService profileService;
    private final EmployeeService employeeService;

    public UserService(
            UserRepository repository,
            UserMapper mapper,
            PasswordEncoder passwordEncoder,
            ProfileService profileService,
            EmployeeService employeeService) {
        super(repository, mapper, UserSpecs::byFilter);
        this.passwordEncoder = passwordEncoder;
        this.profileService = profileService;
        this.employeeService = employeeService;
    }

    @Override
    protected void validateCreate(UserRequest request) {
        if (repository.existsByUsernameIgnoreCase(request.username())) {
            throw new ResourceAlreadyExistsException(MSG_USERNAME_ALREADY_EXISTS);
        }
        if (repository.existsByEmployeePublicId(request.employeeId())) {
            throw new ResourceAlreadyExistsException(MSG_USER_EMPLOYEE_ALREADY_LINKED);
        }
    }

    @Override
    protected void validateUpdate(UUID id, UserRequest request, User entity) {
        if (repository.existsByUsernameIgnoreCaseAndPublicIdNot(request.username(), id)) {
            throw new ResourceAlreadyExistsException(MSG_USERNAME_ALREADY_EXISTS);
        }
        if (repository.existsByEmployeePublicIdAndPublicIdNot(request.employeeId(), id)) {
            throw new ResourceAlreadyExistsException(MSG_USER_EMPLOYEE_ALREADY_LINKED);
        }
    }

    @Override
    protected void beforeCreate(UserRequest request, User entity) {
        entity.setPassword(passwordEncoder.encode(request.password()));
        assignProfileAndEmployee(
                entity,
                TenantContext.requireWriteTenantId(),
                request.profile(),
                request.employeeId());
    }

    @Override
    protected void beforeUpdate(UUID id, UserRequest request, User entity) {
        if (StringUtils.hasText(request.password())) {
            entity.setPassword(passwordEncoder.encode(request.password()));
        }
        assignProfileAndEmployee(
                entity, entity.getTenantId(), request.profile(), request.employeeId());
    }

    private void assignProfileAndEmployee(
            User entity, Long tenantId, UUID profileId, UUID employeeId) {
        entity.setProfile(profileService.requireByPublicIdAndTenant(profileId, tenantId));
        entity.setEmployee(employeeService.requireByPublicIdAndTenant(employeeId, tenantId));
    }
}
