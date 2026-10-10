package br.com.core.base.api.modules.setting.profile.controller;

import static br.com.core.base.api.modules.setting.profile.constant.ProfileConstants.*;

import br.com.core.base.api.common.controller.BaseController;
import br.com.core.base.api.modules.setting.profile.domain.Profile;
import br.com.core.base.api.modules.setting.profile.dto.ProfileRequest;
import br.com.core.base.api.modules.setting.profile.dto.ProfileResponse;
import br.com.core.base.api.modules.setting.profile.dto.ProfileSearchFilter;
import br.com.core.base.api.modules.setting.profile.repository.ProfileRepository;
import br.com.core.base.api.modules.setting.profile.service.ProfileService;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.UUID;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(PROFILE_BASE_PATH)
@Tag(name = SWAGGER_TAG_NAME, description = SWAGGER_TAG_DESCRIPTION)
public class ProfileController extends
        BaseController<Profile, UUID, ProfileRequest, ProfileSearchFilter, ProfileResponse, ProfileRepository> {

    public ProfileController(ProfileService service) {
        super(service, RESOURCE_NAME);
    }
}