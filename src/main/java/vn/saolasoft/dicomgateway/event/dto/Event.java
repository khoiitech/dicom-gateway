package vn.saolasoft.dicomgateway.event.dto;

import lombok.Getter;
import lombok.Setter;
import org.springframework.context.ApplicationEvent;

@Getter
@Setter
public class Event extends ApplicationEvent {

    private boolean asynchronous;

    private String transactionId;

    public Event(Object source, String transactionId, boolean asynchronous) {
        super(source);
        this.transactionId = transactionId;
        this.asynchronous = asynchronous;
    }
}
