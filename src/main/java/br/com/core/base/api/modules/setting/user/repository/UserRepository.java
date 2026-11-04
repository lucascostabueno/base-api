package br.com.core.base.api.modules.setting.user.repository;

import br.com.core.base.api.common.repository.BaseRepository;
import br.com.core.base.api.modules.setting.user.domain.User;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends BaseRepository<User, Long> { }
