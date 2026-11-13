package br.com.core.base.api.modules.setting.company.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.Optional;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Immutable;

@Entity
@Getter
@Immutable
@Table(name = "companies")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AuthCompany {

    @Id
    @Column(name = "id")
    private Long id;

    @Column(name = "public_id")
    private UUID publicId;

    @Column(name = "is_active", nullable = false)
    private boolean active;

    @Getter(AccessLevel.NONE)
    @Column(name = "parent_id")
    private Long parentId;

    public Optional<Long> getParentId() {
        return Optional.ofNullable(parentId);
    }
}
