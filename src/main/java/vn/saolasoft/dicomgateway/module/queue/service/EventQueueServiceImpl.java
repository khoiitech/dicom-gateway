package vn.saolasoft.dicomgateway.module.queue.service;

import org.springframework.stereotype.Service;
import vn.saolasoft.core.application.service.AuditedCrudServiceImpl;
import vn.saolasoft.core.web.utils.SearchOperator;
import vn.saolasoft.dicomgateway.module.queue.dto.EventQueueDTO;
import vn.saolasoft.dicomgateway.module.queue.jpa.EventQueue;
import vn.saolasoft.dicomgateway.module.queue.jpa.EventQueueRepository;
import vn.saolasoft.dicomgateway.module.queue.jpa.EventQueue_;
import vn.saolasoft.dicomgateway.util.Caller;

import java.util.List;
import java.util.Map;
import java.util.Set;

@Service("eventQueueService")
public class EventQueueServiceImpl extends AuditedCrudServiceImpl<EventQueueDTO, EventQueue, Long, Caller, Long> implements EventQueueService {

    private final EventQueueRepository eventQueueRepository;

    protected EventQueueServiceImpl(EventQueueRepository eventQueueRepository) {
        super(eventQueueRepository, EventQueue.class);
        this.eventQueueRepository = eventQueueRepository;
    }

    @Override
    public EventQueueDTO mapToEntityDto(EventQueue eventQueue) {
        return new EventQueueDTO(eventQueue);
    }

    @Override
    public Set<String> getSortableKeys() {
        Set<String> sorts = super.getSortableKeys();
        sorts.add(EventQueue_.SCHEDULED_TIME);
        sorts.add(EventQueue_.NUMBER_OF_RETRIES);
        return sorts;
    }

    @Override
    public Map<String, List<SearchOperator>> getSearchableKeys() {
        Map<String, List<SearchOperator>> keys = super.getSearchableKeys();
        keys.put(EventQueue_.TYPE, List.of(SearchOperator.EQUALS));
        keys.put(EventQueue_.STATUS, List.of(SearchOperator.CONTAINS));
        keys.put(EventQueue_.APPLICATION_ID, List.of(SearchOperator.EQUALS));
        keys.put(EventQueue_.SCHEDULED_TIME, List.of(SearchOperator.LESS_THAN_OR_EQUAL));
        keys.put(EventQueue_.NUMBER_OF_RETRIES, List.of(SearchOperator.LESS_THAN_OR_EQUAL));
        return keys;
    }
}
