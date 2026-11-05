package br.com.core.base.api.modules.setting.company.domain;

import br.com.core.base.api.common.domain.BaseEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Filter;

import static br.com.core.base.api.common.multitenancy.TenantFilterConstants.*;

@Entity
@Table(name = "company_addresses")
@Filter(name = TENANT_FILTER, condition = COMPANY_ADDRESS_CONDITION)
@Filter(name = TENANT_DENY_ALL_FILTER)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CompanyAddress extends BaseEntity {

    @Id
    @Column(name = "company_id")
    private Long id;

    @Column(name = "zip_code", nullable = false, length = 9)
    private String zipCode;

    @Column(name = "address", nullable = false, length = 100)
    private String address;

    @Column(name = "number", nullable = false, length = 10)
    private String number;

    @Column(name = "complement", columnDefinition = "TEXT")
    private String complement;

    @Column(name = "neighborhood", nullable = false, length = 100)
    private String neighborhood;

    @Column(name = "city", nullable = false, length = 100)
    private String city;

    @Column(name = "state", nullable = false, length = 2)
    private String state;

    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "company_id")
    private Company company;
}
