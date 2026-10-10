package br.com.core.base.api.modules.setting.company.dto;

import static br.com.core.base.api.common.constant.MessageConstants.MSG_EXACT_SIZE_2;
import static br.com.core.base.api.common.constant.MessageConstants.MSG_MAX_SIZE_10;
import static br.com.core.base.api.common.constant.MessageConstants.MSG_MAX_SIZE_100;
import static br.com.core.base.api.common.constant.MessageConstants.MSG_REQUIRED_FIELD;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CompanyAddressRequest(
        @NotBlank(message = MSG_REQUIRED_FIELD)
        String zipCode,

        @NotBlank(message = MSG_REQUIRED_FIELD)
        @Size(max = 100, message = MSG_MAX_SIZE_100)
        String address,

        @NotBlank(message = MSG_REQUIRED_FIELD)
        @Size(max = 10, message = MSG_MAX_SIZE_10)
        String number,

        String complement,

        @NotBlank(message = MSG_REQUIRED_FIELD)
        @Size(max = 100, message = MSG_MAX_SIZE_100)
        String neighborhood,

        @NotBlank(message = MSG_REQUIRED_FIELD)
        @Size(max = 100, message = MSG_MAX_SIZE_100)
        String city,

        @NotBlank(message = MSG_REQUIRED_FIELD)
        @Size(min = 2, max = 2, message = MSG_EXACT_SIZE_2)
        String state
) {}