package br.com.core.base.api.modules.setting.company.domain;

import static br.com.core.base.api.common.multitenancy.TenantFilterConstants.*;

import br.com.core.base.api.common.domain.BaseFullAuditEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Filter;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "companies")
@Filter(name = TENANT_FILTER, condition = COMPANY_CONDITION)
@Filter(name = TENANT_DENY_ALL_FILTER)
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = false)
public class Company extends BaseFullAuditEntity {

    @Id
    @EqualsAndHashCode.Include
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", updatable = false, nullable = false)
    private Long id;

    @Column(name = "is_active", nullable = false)
    private boolean isActive = true;

    @Column(name = "company", nullable = false, length = 100)
    private String company;

    @Column(name = "corporate_name", nullable = false, length = 100)
    private String corporateName;

    @Column(name = "cnpj", nullable = false, length = 14)
    private String cnpj;

    @Column(name = "parent_id", insertable = false, updatable = false)
    private Long parentId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id", updatable = false)
    private Company parent;

    public boolean isBranch() {
        return parentId != null || parent != null;
    }
}
