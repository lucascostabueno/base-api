package br.com.core.base.api.modules.registration.employee.dto;

import static br.com.core.base.api.common.constant.MessageConstants.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.hibernate.validator.constraints.br.CPF;

public record EmployeeRequest(
        @NotBlank(message = MSG_REQUIRED_FIELD)
        String name,

        @NotBlank(message = MSG_REQUIRED_FIELD)
        @CPF(message = MSG_INVALID_CPF)
        String cpf,

        @NotBlank(message = MSG_REQUIRED_FIELD)
        @Email(message = MSG_INVALID_EMAIL)
        String email
) {}