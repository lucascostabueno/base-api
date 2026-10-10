package br.com.core.base.api.modules.registration.employee.dto;

import java.util.UUID;

public record EmployeeSearchFilter(UUID id,String name,String cpf,String email){}
