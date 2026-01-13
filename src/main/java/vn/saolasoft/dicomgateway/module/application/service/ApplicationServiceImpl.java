package vn.saolasoft.dicomgateway.module.application.service;

import org.springframework.stereotype.Service;
import vn.saolasoft.core.application.exception.AppException;
import vn.saolasoft.core.application.service.caching.AuditedCrudServiceWithCacheImpl;
import vn.saolasoft.dicomgateway.module.application.dto.ApplicationDTO;
import vn.saolasoft.dicomgateway.module.application.jpa.Application;
import vn.saolasoft.dicomgateway.module.application.jpa.ApplicationRepository;
import vn.saolasoft.dicomgateway.module.application.service.cache.ApplicationCache;
import vn.saolasoft.dicomgateway.util.Caller;

import java.util.List;

@Service("applicationServiceImpl")
public class ApplicationServiceImpl extends AuditedCrudServiceWithCacheImpl<ApplicationDTO, Application, Long, Caller, Long> implements ApplicationService {

    private final ApplicationRepository applicationRepository;

    private final ApplicationCache applicationCache;

    protected ApplicationServiceImpl(ApplicationRepository applicationRepository, ApplicationCache applicationCache) {
        super(applicationRepository, Application.class, applicationCache);
        this.applicationRepository = applicationRepository;
        this.applicationCache = applicationCache;
    }

    @Override
    public ApplicationDTO mapToEntityDto(Application application) {
        return new ApplicationDTO(application);
    }

    @Override
    public List<ApplicationDTO> getAllEnabledApplications() throws AppException {
        List<Application> apps = applicationRepository.findAllByEnabledTrue();
        return mapToGetListOutputDto(apps);
    }
}
