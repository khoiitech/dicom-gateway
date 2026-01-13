package vn.saolasoft.dicomgateway.integrate;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import vn.saolasoft.dicomgateway.module.application.dto.ApplicationType;

@Component
public class IntegrateFactory {

    // Config factory method for RIS, Store server, DCM_ARCH

    private final Worker archivedService;

    private final Worker risService;

    private final Worker storeService;

    public IntegrateFactory(@Qualifier("archivedService") Worker archivedService,
                            @Qualifier("risService") Worker risService,
                            @Qualifier("storeService") Worker storeService) {
        this.archivedService = archivedService;
        this.risService = risService;
        this.storeService = storeService;
    }

    public Worker getWorker(ApplicationType applicationType) {
        return switch (applicationType) {
            case DICOM_SCP -> archivedService;
            case RIS -> risService;
            case STORE_SERVER -> storeService;
            default -> throw new IllegalArgumentException("Invalid application type: " + applicationType);
        };
    }
}
