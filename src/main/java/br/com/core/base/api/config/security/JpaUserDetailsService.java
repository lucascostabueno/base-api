package br.com.core.base.api.config.security;

import static br.com.core.base.api.common.constant.MessageConstants.*;

import br.com.core.base.api.modules.auth.domain.AuthenticatedUser;
import br.com.core.base.api.modules.setting.user.repository.AuthUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class JpaUserDetailsService implements UserDetailsService {
    private final AuthUserRepository authUserRepository;

    @Override
    public UserDetails loadUserByUsername(String username) {
        return authUserRepository
                .findByUsernameWithCompany(username)
                .map(AuthenticatedUser::new)
                .orElseThrow(() -> new UsernameNotFoundException(MSG_BAD_CREDENTIALS));
    }
}
