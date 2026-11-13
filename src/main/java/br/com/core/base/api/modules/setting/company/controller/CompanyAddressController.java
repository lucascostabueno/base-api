package br.com.core.base.api.modules.setting.company.controller;

import static br.com.core.base.api.modules.setting.company.constant.CompanyConstants.*;

import br.com.core.base.api.common.controller.BaseReadController;
import br.com.core.base.api.modules.setting.company.domain.CompanyAddress;
import br.com.core.base.api.modules.setting.company.dto.CompanyAddressRequest;
import br.com.core.base.api.modules.setting.company.dto.CompanyAddressResponse;
import br.com.core.base.api.modules.setting.company.dto.CompanyAddressSearchFilter;
import br.com.core.base.api.modules.setting.company.repository.CompanyAddressRepository;
import br.com.core.base.api.modules.setting.company.service.CompanyAddressService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(COMPANY_ADDRESS_BASE_PATH)
@Tag(name = COMPANY_ADDRESS_TAG_NAME, description = COMPANY_ADDRESS_TAG_DESCRIPTION)
public class CompanyAddressController
        extends BaseReadController<
                CompanyAddress,
                CompanyAddressRequest,
                CompanyAddressSearchFilter,
                CompanyAddressResponse,
                CompanyAddressRepository> {

    public CompanyAddressController(CompanyAddressService service) {
        super(service, RESOURCE_COMPANY_ADDRESS);
    }
}
