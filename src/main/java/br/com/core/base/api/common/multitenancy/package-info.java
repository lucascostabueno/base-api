@FilterDef(name = TENANT_FILTER, defaultCondition = TENANT_CONDITION, applyToLoadByKey = true,
    parameters = @ParamDef(name = TENANT_IDS_PARAM, type = UUID.class))
@FilterDef(name = TENANT_DENY_ALL_FILTER, defaultCondition = DENY_ALL_CONDITION,
    applyToLoadByKey = true)
package br.com.core.base.api.common.multitenancy;

import org.hibernate.annotations.FilterDef;
import org.hibernate.annotations.ParamDef;

import java.util.UUID;

import static br.com.core.base.api.common.multitenancy.TenantFilterConstants.DENY_ALL_CONDITION;
import static br.com.core.base.api.common.multitenancy.TenantFilterConstants.TENANT_CONDITION;
import static br.com.core.base.api.common.multitenancy.TenantFilterConstants.TENANT_DENY_ALL_FILTER;
import static br.com.core.base.api.common.multitenancy.TenantFilterConstants.TENANT_FILTER;
import static br.com.core.base.api.common.multitenancy.TenantFilterConstants.TENANT_IDS_PARAM;
