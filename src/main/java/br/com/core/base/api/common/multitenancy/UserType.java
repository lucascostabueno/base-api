package br.com.core.base.api.common.multitenancy;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum UserType {
    GLOBAL_OPERATOR(TenantAccessLevel.ROOT),
    MATRIX_ADMIN(TenantAccessLevel.MATRIX),
    STANDALONE_USER(TenantAccessLevel.MATRIX),
    BRANCH_OPERATOR(TenantAccessLevel.BRANCH);

    private final TenantAccessLevel accessLevel;
}
