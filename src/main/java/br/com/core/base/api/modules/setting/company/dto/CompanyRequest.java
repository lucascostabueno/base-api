package br.com.core.base.api.modules.setting.company.dto;

import static br.com.core.base.api.common.constant.MessageConstants.*;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.UUID;
import org.hibernate.validator.constraints.br.CNPJ;

public record CompanyRequest(
        @NotBlank(message = MSG_REQUIRED_FIELD) @Size(max = 100, message = MSG_MAX_SIZE_100)
                String company,
        @NotBlank(message = MSG_REQUIRED_FIELD) @Size(max = 100, message = MSG_MAX_SIZE_100)
                String corporateName,
        @NotBlank(message = MSG_REQUIRED_FIELD) @CNPJ(message = MSG_INVALID_CNPJ) String cnpj,
        @Valid @NotNull(message = MSG_ADDRESS_REQUIRED) CompanyAddressRequest address,
        UUID parentId) {}
