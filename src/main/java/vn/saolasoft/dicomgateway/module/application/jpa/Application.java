package vn.saolasoft.dicomgateway.module.application.jpa;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import vn.saolasoft.core.domain.entity.AuditedSerialIdEntity;
import vn.saolasoft.dicomgateway.module.application.dto.ApplicationType;

@Entity
@Table(name = "application")
@Getter
@Setter
public class Application extends AuditedSerialIdEntity {

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "description")
    private String description;

    @Column(name = "url", nullable = false)
    private String url;

    @Column(name = "authentication")
    private String authentication;

    @Column(name = "enabled")
    private boolean enabled;

    @Column(name = "config")
    private String config;

    @Column(name = "ae_title")
    private String aeTitle;

    @Column(name = "type", nullable = false)
    @Enumerated(EnumType.STRING)
    private ApplicationType type;

}
