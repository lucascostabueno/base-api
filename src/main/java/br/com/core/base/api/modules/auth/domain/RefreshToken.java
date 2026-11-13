package br.com.core.base.api.modules.auth.domain;

import br.com.core.base.api.modules.setting.user.domain.AuthUser;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

import static br.com.core.base.api.common.utils.CryptoUtils.hashToken;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "refresh_tokens")
public class RefreshToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", updatable = false, nullable = false)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private AuthUser user;

    @Column(name = "token", nullable = false, unique = true)
    private String token;

    @Transient
    private String rawToken;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Column(name = "revoked", nullable = false)
    private Boolean revoked = Boolean.FALSE;

    public RefreshToken(AuthUser user, Instant expiresAt) {
        this.user = user;
        this.rawToken = UUID.randomUUID().toString();
        this.token = hashToken(this.rawToken);
        this.expiresAt = expiresAt;
    }

    public void revoke() {
        this.revoked = Boolean.TRUE;
    }

    public boolean isExpired() {
        return expiresAt.isBefore(Instant.now());
    }
}