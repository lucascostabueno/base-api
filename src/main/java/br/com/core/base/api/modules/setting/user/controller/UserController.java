package br.com.core.base.api.modules.setting.user.controller;

import static br.com.core.base.api.modules.setting.user.constant.UserConstants.*;

import br.com.core.base.api.common.controller.BaseController;
import br.com.core.base.api.modules.setting.user.domain.User;
import br.com.core.base.api.modules.setting.user.dto.UserRequest;
import br.com.core.base.api.modules.setting.user.dto.UserResponse;
import br.com.core.base.api.modules.setting.user.dto.UserSearchFilter;
import br.com.core.base.api.modules.setting.user.repository.UserRepository;
import br.com.core.base.api.modules.setting.user.service.UserService;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.UUID;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(USER_BASE_PATH)
@Tag(name = SWAGGER_TAG_NAME, description = SWAGGER_TAG_DESCRIPTION)
public class UserController extends
        BaseController<User, UUID, UserRequest, UserSearchFilter, UserResponse, UserRepository> {

    public UserController(UserService service) {
        super(service, RESOURCE_NAME);
    }
}