package vn.saolasoft.dicomgateway.module.transaction.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import vn.saolasoft.core.domain.entity.AuditedEntity;

@Entity
@Table(name = "transaction")
@Getter
@Setter
public class Transaction extends AuditedEntity<String, Long> {

    @Column(name = "payload")
    private String payload;
}
