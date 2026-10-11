package br.com.core.base.api.modules.setting.user.service;

import br.com.core.base.api.common.service.BaseService;
import br.com.core.base.api.modules.registration.employee.domain.Employee;
import br.com.core.base.api.modules.registration.employee.repository.EmployeeRepository;
import br.com.core.base.api.modules.setting.profile.domain.Profile;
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
    extends BaseService<User, UUID, UserRequest, UserSearchFilter, UserResponse, UserRepository> {

  private final PasswordEncoder passwordEncoder;
  private final ProfileRepository profileRepository;
  private final EmployeeRepository employeeRepository;

  public UserService(UserRepository repository, UserMapper mapper, PasswordEncoder passwordEncoder,
      ProfileRepository profileRepository, EmployeeRepository employeeRepository) {
    super(repository, mapper);
    this.passwordEncoder = passwordEncoder;
    this.profileRepository = profileRepository;
    this.employeeRepository = employeeRepository;
  }

  @Override
  protected Specification<User> buildSpecification(UserSearchFilter filter) {
    return UserSpecs.byFilter(filter);
  }

  @Override
  protected void beforeCreate(UserRequest request, User entity) {
    entity.setPassword(passwordEncoder.encode(request.password()));
    assignProfileAndEmployee(entity, request.profile(), request.employeeId());
  }

  @Override
  protected void beforeUpdate(UUID id, UserRequest request, User entity) {
    if (request.password() != null && !request.password().isBlank()) {
      entity.setPassword(passwordEncoder.encode(request.password()));
    }
    assignProfileAndEmployee(entity, request.profile(), request.employeeId());
  }

  private void assignProfileAndEmployee(User entity, UUID profileId, UUID employeeId) {
    if (!profileRepository.existsById(profileId))
      throw new RuntimeException(MSG_PROFILE_NOT_FOUND);
    Profile profile = profileRepository.getReferenceById(profileId);
    entity.setProfile(profile);

    if (!employeeRepository.existsById(employeeId))
      throw new RuntimeException(MSG_EMPLOYEE_NOT_FOUND);
    Employee employee = employeeRepository.getReferenceById(employeeId);
    entity.setEmployee(employee);
  }
}
