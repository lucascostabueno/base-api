package br.com.core.base.api.modules.setting.user.domain;

import br.com.core.base.api.common.multitenancy.UserType;
import br.com.core.base.api.modules.setting.company.domain.AuthCompany;
import br.com.core.base.api.modules.setting.profile.domain.AuthProfile;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.hibernate.annotations.Immutable;

import java.util.Optional;
import java.util.UUID;

@Entity
@Getter
@Immutable
@RequiredArgsConstructor
@Table(name = "users")
public class AuthUser {

    @Id
    @Column(name = "id")
    private Long id;

    @Column(name = "public_id")
    private UUID publicId;

    @Column(name = "username")
    private String username;

    @Column(name = "password")
    private String password;

    @Column(name = "tenant_id")
    private Long tenantId;

    @Enumerated(EnumType.STRING)
    @Column(name = "user_type")
    private UserType userType;

    @Getter(AccessLevel.NONE)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tenant_id", insertable = false, updatable = false)
    private AuthCompany company;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "profile_id", insertable = false, updatable = false)
    private AuthProfile profile;

    public Optional<Long> getParentTenantId() {
        return Optional.ofNullable(company).flatMap(AuthCompany::getParentId);
    }

    public boolean isCompanyActive() {
        return Optional.ofNullable(company).map(AuthCompany::isActive).orElse(false);
    }
}
