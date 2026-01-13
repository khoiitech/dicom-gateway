package vn.saolasoft.dicomgateway.integrate;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import vn.saolasoft.core.web.utils.SearchCriteria;
import vn.saolasoft.core.web.utils.SearchOperator;
import vn.saolasoft.dicomgateway.module.application.service.ApplicationService;
import vn.saolasoft.dicomgateway.module.queue.dto.EventType;
import vn.saolasoft.dicomgateway.module.queue.jpa.EventQueue_;
import vn.saolasoft.dicomgateway.module.queue.service.EventQueueService;
import vn.saolasoft.dicomgateway.util.TransactionStatus;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Component
public class EventQueueMetadataScheduler extends BaseEventQueueScheduler {

    public EventQueueMetadataScheduler(EventQueueService eventQueueService,
                                       ApplicationService applicationService,
                                       IntegrateFactory integrateFactory) {
        super(eventQueueService, applicationService, integrateFactory);
    }

    @Override
    public List<SearchCriteria> makeCriteriaFilter() {
        List<SearchCriteria> queries = new ArrayList<>();
        queries.add(new SearchCriteria(EventQueue_.TYPE, SearchOperator.EQUALS, EventType.METADATA_TRANSFER.name()));
        queries.add(new SearchCriteria(EventQueue_.SCHEDULED_TIME, SearchOperator.LESS_THAN_OR_EQUAL, LocalDateTime.now().toString()));
        queries.add(new SearchCriteria(EventQueue_.NUMBER_OF_RETRIES, SearchOperator.LESS_THAN_OR_EQUAL, "5"));
        queries.add(new SearchCriteria(EventQueue_.STATUS, SearchOperator.CONTAINS,
                String.join(",", TransactionStatus.NOT_STARTED.name(), TransactionStatus.FAILED.name())));
        return queries;
    }

    @Scheduled(fixedDelayString = "${eventQueue.delay:60000}")
    public void processEventQueues() {
        logger.info("Processing metadata event queue");
        process();
        logger.info("Processing metadata event queue done");
    }
}
