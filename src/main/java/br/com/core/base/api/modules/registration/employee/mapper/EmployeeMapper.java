package br.com.core.base.api.modules.registration.employee.mapper;

import br.com.core.base.api.common.mapper.BaseMapper;
import br.com.core.base.api.modules.registration.employee.domain.Employee;
import br.com.core.base.api.modules.registration.employee.dto.EmployeeRequest;
import br.com.core.base.api.modules.registration.employee.dto.EmployeeResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface EmployeeMapper extends BaseMapper<Employee, EmployeeRequest, EmployeeResponse> {

    @Override
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "publicId", ignore = true)
    Employee toEntity(EmployeeRequest request);

    @Override
    @Mapping(target = "id", source = "publicId")
    EmployeeResponse toResponse(Employee entity);

    @Override
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "publicId", ignore = true)
    void updateEntity(EmployeeRequest dto, @MappingTarget Employee entity);
}
