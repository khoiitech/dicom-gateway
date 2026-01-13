package vn.saolasoft.dicomgateway.module.application.service;

import vn.saolasoft.core.application.exception.AppException;
import vn.saolasoft.core.application.service.AuditedCrudService;
import vn.saolasoft.dicomgateway.module.application.dto.ApplicationDTO;
import vn.saolasoft.dicomgateway.module.application.jpa.Application;
import vn.saolasoft.dicomgateway.util.Caller;

import java.util.List;

public interface ApplicationService extends AuditedCrudService<ApplicationDTO, Application, Long, Caller, Long> {
    List<ApplicationDTO> getAllEnabledApplications() throws AppException;
}
