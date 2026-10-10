package br.com.core.base.api.modules.registration.employee.controller;

import br.com.core.base.api.common.controller.BaseController;
import br.com.core.base.api.modules.registration.employee.domain.Employee;
import br.com.core.base.api.modules.registration.employee.dto.EmployeeRequest;
import br.com.core.base.api.modules.registration.employee.dto.EmployeeResponse;
import br.com.core.base.api.modules.registration.employee.dto.EmployeeSearchFilter;
import br.com.core.base.api.modules.registration.employee.repository.EmployeeRepository;
import br.com.core.base.api.modules.registration.employee.service.EmployeeService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

import static br.com.core.base.api.modules.registration.employee.constant.EmployeeConstants.*;

@RestController
@RequestMapping(EMPLOYEE_BASE_PATH)
@Tag(name = SWAGGER_TAG_NAME, description = SWAGGER_TAG_DESCRIPTION)
public class EmployeeController extends
    BaseController<Employee, UUID, EmployeeRequest, EmployeeSearchFilter, EmployeeResponse, EmployeeRepository> {

  public EmployeeController(EmployeeService service) {
    super(service, RESOURCE_NAME);
  }
}
