package vn.saolasoft.dicomgateway.integrate;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.util.Pair;
import vn.saolasoft.core.application.dto.PagedAndSortedResultRequestDto;
import vn.saolasoft.core.web.utils.SearchCriteria;
import vn.saolasoft.core.web.utils.SearchOperator;
import vn.saolasoft.dicomgateway.module.application.dto.ApplicationDTO;
import vn.saolasoft.dicomgateway.module.application.service.ApplicationService;
import vn.saolasoft.dicomgateway.module.queue.dto.EventQueueDTO;
import vn.saolasoft.dicomgateway.module.queue.dto.EventType;
import vn.saolasoft.dicomgateway.module.queue.jpa.EventQueue_;
import vn.saolasoft.dicomgateway.module.queue.service.EventQueueService;
import vn.saolasoft.dicomgateway.util.Caller;
import vn.saolasoft.dicomgateway.util.TransactionStatus;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public abstract class BaseEventQueueScheduler {

    protected final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final EventQueueService eventQueueService;

    private final ApplicationService applicationService;

    private final IntegrateFactory integrateFactory;

    protected BaseEventQueueScheduler(EventQueueService eventQueueService,
                                      ApplicationService applicationService,
                                      IntegrateFactory integrateFactory) {
        this.eventQueueService = eventQueueService;
        this.applicationService = applicationService;
        this.integrateFactory = integrateFactory;
    }

    protected List<EventQueueDTO> getEventQueues() {
        List<SearchCriteria> queries = makeCriteriaFilter();

        PagedAndSortedResultRequestDto paging = new PagedAndSortedResultRequestDto();
        paging.setOffset(0);
        paging.setLimit(100);

        return eventQueueService.getPage(queries, paging).getElements();
    }

    public abstract List<SearchCriteria> makeCriteriaFilter();

    protected void processEachQueue(EventQueueDTO eventQueue) {
        try {
            // Update into IN_PROGRESS
            updateStatus(eventQueue, TransactionStatus.IN_PROGRESS);

            // Process event
            ApplicationDTO app = applicationService.get(eventQueue.getApplicationId()); // Get in cache (Avoid n+1)
            if (app == null) {
                updateFailed(eventQueue, "Application not found");
                return;
            }

            // Base on type will send to target
            Worker worker = integrateFactory.getWorker(app.getType());
            Pair<Boolean, String> result = worker.process(app, eventQueue);

            // Update done or failed queue
            if (result.getFirst()) {
                deleteQueue(eventQueue);
            } else {
                updateFailed(eventQueue, result.getSecond());
            }
        } catch (Exception ex) {
            logger.error("Failed to process event queue", ex);
            updateFailed(eventQueue, ex.getMessage());
        }
    }

    protected void process() {
        List<EventQueueDTO> eventQueues = getEventQueues();
        if (eventQueues == null || eventQueues.isEmpty()) {
            logger.info("No event queue found");
            return;
        }

        for (EventQueueDTO eventQueue : eventQueues) {
            processEachQueue(eventQueue);
        }
    }

    protected void deleteQueue(EventQueueDTO eventQueue) {
        try {
            eventQueueService.delete(eventQueue.getId(), Caller.system());
            logger.info("Event queue {} deleted", eventQueue.getId());
        } catch (Exception e) {
            logger.error("Failed to delete event queue", e);
        }
    }

    protected void updateStatus(EventQueueDTO eventQueue, TransactionStatus status) {
        try {
            eventQueue.setStatus(status);
            eventQueueService.update(eventQueue.getId(), eventQueue, Caller.system());
            logger.info("Event queue {} updated to {} done", eventQueue.getId(), status);
        } catch (Exception e) {
            logger.error("Failed to update event queue to {}", status, e);
        }
    }

    protected void updateFailed(EventQueueDTO eventQueue, String failedReason) {
        try {
            eventQueue.setStatus(TransactionStatus.FAILED);
            eventQueue.setFailureReason(failedReason);
            eventQueue.setNumberOfRetries(eventQueue.getNumberOfRetries() + 1);
            eventQueue.setScheduledTime(LocalDateTime.now().plusMinutes(5));
            eventQueueService.update(eventQueue.getId(), eventQueue, Caller.system());
            logger.info("Event queue {} updated to FAILED done", eventQueue.getId());
        } catch (Exception e) {
            logger.error("Failed to update event queue to FAILED", e);
        }
    }
}
