package vn.saolasoft.dicomgateway.module.queue.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import vn.saolasoft.core.domain.entity.AuditedSerialIdEntity;

import java.time.LocalDateTime;

@Entity
@Table(name = "event_queue")
@Getter
@Setter
public class EventQueue extends AuditedSerialIdEntity {

    @Column(name = "transaction_id")
    private String transactionId;

    @Column(name = "app_id")
    private Long applicationId;

    @Column(name = "status")
    private String status;

    @Column(name = "num_of_retries")
    private int numberOfRetries;

    @Column(name = "scheduled_time")
    private LocalDateTime scheduledTime;

    @Column(name = "failed_reason")
    private String failureReason;

    @Column(name = "payload")
    private String payload;

    @Column(name = "type")
    private String type;
}
