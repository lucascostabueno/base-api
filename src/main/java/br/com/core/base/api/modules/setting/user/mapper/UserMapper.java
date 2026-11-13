package br.com.core.base.api.modules.setting.user.mapper;

import br.com.core.base.api.common.mapper.BaseMapper;
import br.com.core.base.api.modules.setting.user.domain.User;
import br.com.core.base.api.modules.setting.user.dto.UserRequest;
import br.com.core.base.api.modules.setting.user.dto.UserResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface UserMapper extends BaseMapper<User, UserRequest, UserResponse> {

    @Override
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "publicId", ignore = true)
    @Mapping(target = "profile", ignore = true)
    @Mapping(target = "employee", ignore = true)
    User toEntity(UserRequest request);

    @Override
    @Mapping(target = "id", source = "publicId")
    @Mapping(target = "employeeId", source = "employee.publicId")
    UserResponse toResponse(User entity);

    @Override
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "publicId", ignore = true)
    @Mapping(target = "password", ignore = true)
    @Mapping(target = "profile", ignore = true)
    @Mapping(target = "employee", ignore = true)
    void updateEntity(UserRequest request, @MappingTarget User entity);
}
