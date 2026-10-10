package br.com.core.base.api.modules.setting.company.dto;

import static br.com.core.base.api.common.constant.MessageConstants.MSG_ADDRESS_REQUIRED;
import static br.com.core.base.api.common.constant.MessageConstants.MSG_INVALID_CNPJ;
import static br.com.core.base.api.common.constant.MessageConstants.MSG_MAX_SIZE_100;
import static br.com.core.base.api.common.constant.MessageConstants.MSG_REQUIRED_FIELD;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.br.CNPJ;

public record CompanyRequest(
        @NotBlank(message = MSG_REQUIRED_FIELD)
        @Size(max = 100, message = MSG_MAX_SIZE_100)
        String company,

        @NotBlank(message = MSG_REQUIRED_FIELD)
        @Size(max = 100, message = MSG_MAX_SIZE_100)
        String corporateName,

        @NotBlank(message = MSG_REQUIRED_FIELD)
        @CNPJ(message = MSG_INVALID_CNPJ)
        String cnpj,

        @Valid
        @NotNull(message = MSG_ADDRESS_REQUIRED)
        CompanyAddressRequest address
) {}