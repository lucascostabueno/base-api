package br.com.core.base.api.modules.setting.company.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Immutable;

import java.util.Optional;
import java.util.UUID;

@Entity
@Getter
@Immutable
@Table(name = "companies")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AuthCompany {

  @Id
  @Column(name = "id")
  private UUID id;

  @Getter(AccessLevel.NONE)
  @Column(name = "parent_id")
  private UUID parentId;

  public Optional<UUID> getParentId() {
    return Optional.ofNullable(parentId);
  }
}
