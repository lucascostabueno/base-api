package br.com.core.base.api.modules.setting.company.controller;

import static br.com.core.base.api.modules.setting.company.constant.CompanyConstants.*;

import br.com.core.base.api.common.controller.BaseController;
import br.com.core.base.api.modules.setting.company.domain.Company;
import br.com.core.base.api.modules.setting.company.dto.CompanyRequest;
import br.com.core.base.api.modules.setting.company.dto.CompanyResponse;
import br.com.core.base.api.modules.setting.company.dto.CompanySearchFilter;
import br.com.core.base.api.modules.setting.company.repository.CompanyRepository;
import br.com.core.base.api.modules.setting.company.service.CompanyService;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.UUID;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(COMPANY_BASE_PATH)
@Tag(name = COMPANY_TAG_NAME, description = COMPANY_TAG_DESCRIPTION)
public class CompanyController extends
        BaseController<Company, UUID, CompanyRequest, CompanySearchFilter, CompanyResponse, CompanyRepository> {

    public CompanyController(CompanyService service) {
        super(service, RESOURCE_COMPANY);
    }
}