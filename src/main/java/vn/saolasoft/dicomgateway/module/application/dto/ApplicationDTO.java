package vn.saolasoft.dicomgateway.module.application.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import vn.saolasoft.core.application.dto.CreateInput;
import vn.saolasoft.core.application.dto.EntityDto;
import vn.saolasoft.core.application.dto.UpdateInput;
import vn.saolasoft.dicomgateway.module.application.jpa.Application;

@Getter
@Setter
@NoArgsConstructor
public class ApplicationDTO extends EntityDto<Long> implements CreateInput<Application>, UpdateInput<Application> {

    private String name;

    private String description;

    private String url;

    private String authentication;

    private Boolean enabled;

    private String config;

    private String aeTitle;

    private ApplicationType type;

    public ApplicationDTO(Application application) {
        if (application == null) return;

        this.setId(application.getId());
        this.name = application.getName();
        this.description = application.getDescription();
        this.url = application.getUrl();
        this.authentication = application.getAuthentication();
        this.enabled = application.isEnabled();
        this.config = application.getConfig();
        this.aeTitle = application.getAeTitle();
        this.type = application.getType();
    }

    @Override
    public Application mapToEntity() {
        Application application = new Application();
        application.setName(name);
        application.setDescription(description);
        application.setUrl(url);
        application.setAuthentication(authentication);
        application.setEnabled(enabled);
        application.setConfig(config);
        application.setAeTitle(aeTitle);
        application.setType(type);
        return application;
    }

    @Override
    public boolean mapToEntity(Application application) {
        boolean result = false;
        if (name != null) {
            application.setName(name);
            result = true;
        }
        if (description != null) {
            application.setDescription(description);
            result = true;
        }
        if (url != null) {
            application.setUrl(url);
            result = true;
        }
        if (authentication != null) {
            application.setAuthentication(authentication);
            result = true;
        }
        if (enabled != null) {
            application.setEnabled(enabled);
            result = true;
        }
        if (config != null) {
            application.setConfig(config);
            result = true;
        }
        if (aeTitle != null) {
            application.setAeTitle(aeTitle);
            result = true;
        }
        if (type != null) {
            application.setType(type);
            result = true;
        }
        return result;
    }
}
