package vn.saolasoft.dicomgateway.module.queue.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import vn.saolasoft.core.application.dto.CreateInput;
import vn.saolasoft.core.application.dto.EntityDto;
import vn.saolasoft.core.application.dto.UpdateInput;
import vn.saolasoft.dicomgateway.module.queue.jpa.EventQueue;
import vn.saolasoft.dicomgateway.util.TransactionStatus;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
public class EventQueueDTO extends EntityDto<Long> implements CreateInput<EventQueue>, UpdateInput<EventQueue> {

    private String transactionId;

    private Long applicationId;

    private TransactionStatus status;

    private Integer numberOfRetries;

    private LocalDateTime scheduledTime;

    private String failureReason;

    private String payload;

    private EventType type;

    public EventQueueDTO(EventQueue eventQueue) {
        if (eventQueue == null) return;
        setId(eventQueue.getId());
        this.transactionId = eventQueue.getTransactionId();
        this.applicationId = eventQueue.getApplicationId();
        this.status = TransactionStatus.valueOf(eventQueue.getStatus());
        this.numberOfRetries = eventQueue.getNumberOfRetries();
        this.scheduledTime = eventQueue.getScheduledTime();
        this.failureReason = eventQueue.getFailureReason();
        this.payload = eventQueue.getPayload();
        this.type = EventType.valueOf(eventQueue.getType());
    }

    @Override
    public EventQueue mapToEntity() {
        EventQueue queue = new EventQueue();
        queue.setTransactionId(transactionId);
        queue.setApplicationId(applicationId);
        queue.setStatus(status.name());
        queue.setNumberOfRetries(numberOfRetries);
        queue.setScheduledTime(scheduledTime);
        queue.setFailureReason(failureReason);
        queue.setPayload(payload);
        queue.setType(type.name());
        return queue;
    }

    @Override
    public boolean mapToEntity(EventQueue eventQueue) {
        boolean modified = false;
        if (status != null) {
            eventQueue.setStatus(status.name());
            modified = true;
        }
        if (numberOfRetries != null) {
            eventQueue.setNumberOfRetries(numberOfRetries);
            modified = true;
        }
        if (scheduledTime != null) {
            eventQueue.setScheduledTime(scheduledTime);
            modified = true;
        }
        if (failureReason != null) {
            eventQueue.setFailureReason(failureReason);
            modified = true;
        }

        return modified;
    }
}
