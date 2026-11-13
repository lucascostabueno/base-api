package br.com.core.base.api.modules.setting.profile.domain;

import br.com.core.base.api.common.domain.BaseTenantFullAuditEntity;
import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import lombok.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "profiles")
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = false)
public class Profile extends BaseTenantFullAuditEntity {

    @Id
    @EqualsAndHashCode.Include
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", updatable = false, nullable = false)
    private Long id;

    @Column(name = "name", nullable = false)
    private String name;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "profile_permissions",
            joinColumns = @JoinColumn(name = "profile_id"),
            inverseJoinColumns = @JoinColumn(name = "permission_id"))
    private Set<Permission> permissions;

    public Set<Permission> getPermissions() {
        return Optional.ofNullable(this.permissions)
                .orElseGet(() -> this.permissions = new HashSet<>());
    }
}
