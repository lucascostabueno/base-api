package br.com.core.base.api.modules.auth.controller;

import static br.com.core.base.api.modules.auth.constant.AuthConstants.*;

import br.com.core.base.api.modules.auth.dto.LoginRequest;
import br.com.core.base.api.modules.auth.dto.LoginResponse;
import br.com.core.base.api.modules.auth.dto.LogoutRequest;
import br.com.core.base.api.modules.auth.dto.RefreshTokenRequest;
import br.com.core.base.api.modules.auth.service.AuthService;
import br.com.core.base.api.modules.auth.service.RefreshTokenService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping(AUTH_BASE_PATH)
@Tag(name = SWAGGER_TAG_NAME, description = SWAGGER_TAG_DESCRIPTION)
public class AuthController {

    private final AuthService authService;
    private final RefreshTokenService refreshTokenService;

    @PostMapping(PATH_LOGIN)
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.authenticate(request));
    }

    @PostMapping(PATH_REFRESH)
    public ResponseEntity<LoginResponse> refresh(@Valid @RequestBody RefreshTokenRequest request) {
        return ResponseEntity.ok(refreshTokenService.refresh(request));
    }

    @PostMapping(PATH_LOGOUT)
    public ResponseEntity<Void> logout(@Valid @RequestBody LogoutRequest request) {
        refreshTokenService.logout(request);
        return ResponseEntity.noContent().build();
    }
}
