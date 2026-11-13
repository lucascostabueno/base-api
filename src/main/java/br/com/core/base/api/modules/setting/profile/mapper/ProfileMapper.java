package br.com.core.base.api.modules.setting.profile.mapper;

import br.com.core.base.api.common.mapper.BaseMapper;
import br.com.core.base.api.modules.setting.profile.domain.Profile;
import br.com.core.base.api.modules.setting.profile.dto.ProfileRequest;
import br.com.core.base.api.modules.setting.profile.dto.ProfileResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface ProfileMapper extends BaseMapper<Profile, ProfileRequest, ProfileResponse> {

    @Override
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "publicId", ignore = true)
    @Mapping(target = "permissions", ignore = true)
    Profile toEntity(ProfileRequest request);

    @Override
    @Mapping(target = "id", source = "publicId")
    ProfileResponse toResponse(Profile entity);

    @Override
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "publicId", ignore = true)
    @Mapping(target = "permissions", ignore = true)
    void updateEntity(ProfileRequest request, @MappingTarget Profile entity);
}
