package vn.saolasoft.dicomgateway.integrate;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import vn.saolasoft.core.web.utils.SearchCriteria;
import vn.saolasoft.core.web.utils.SearchOperator;
import vn.saolasoft.dicomgateway.module.application.service.ApplicationService;
import vn.saolasoft.dicomgateway.module.queue.dto.EventQueueDTO;
import vn.saolasoft.dicomgateway.module.queue.dto.EventType;
import vn.saolasoft.dicomgateway.module.queue.jpa.EventQueue_;
import vn.saolasoft.dicomgateway.module.queue.service.EventQueueService;
import vn.saolasoft.dicomgateway.util.FileUtil;
import vn.saolasoft.dicomgateway.util.TransactionStatus;
import vn.saolasoft.dicomgateway.util.URIUtil;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Component
public class EventQueueDicomScheduler extends BaseEventQueueScheduler {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Value("${setting.executor.threadPoolSize:4}")
    private int THREAD_POOL_SIZE;

    private final String uploadPath;

    public EventQueueDicomScheduler(EventQueueService eventQueueService,
                                    ApplicationService applicationService,
                                    IntegrateFactory integrateFactory,
                                    @Value("${dicom.temp.baseDir}") String uploadPath) {
        super(eventQueueService, applicationService, integrateFactory);
        this.uploadPath = URIUtil.ensureTrailingSlash(uploadPath);
    }

    @Override
    public List<SearchCriteria> makeCriteriaFilter() {
        List<SearchCriteria> queries = new ArrayList<>();
        queries.add(new SearchCriteria(EventQueue_.TYPE, SearchOperator.EQUALS, EventType.DICOM_TRANSFER.name())); // Filter by type

        queries.add(new SearchCriteria(EventQueue_.SCHEDULED_TIME, SearchOperator.LESS_THAN_OR_EQUAL, LocalDateTime.now().toString()));
        queries.add(new SearchCriteria(EventQueue_.NUMBER_OF_RETRIES, SearchOperator.LESS_THAN_OR_EQUAL, "5"));
        queries.add(new SearchCriteria(EventQueue_.STATUS, SearchOperator.CONTAINS,
                String.join(",", TransactionStatus.NOT_STARTED.name(), TransactionStatus.FAILED.name())));

        return queries;
    }

    @Scheduled(fixedDelayString = "${eventQueue.delay:60000}")
    public void process() {
        logger.info("Processing dicom event queue");

        ExecutorService executor = Executors.newFixedThreadPool(THREAD_POOL_SIZE);
        try {
            List<EventQueueDTO> eventQueues = getEventQueues();

            if (eventQueues == null || eventQueues.isEmpty()) {
                logger.info("No event queue found");
                return;
            }
            List<CompletableFuture<Void>> futures = new ArrayList<>();

            for (EventQueueDTO eventQueue : eventQueues) {
                CompletableFuture<Void> future = CompletableFuture.runAsync(() -> {
                    processEachQueue(eventQueue);
                }, executor);
                futures.add(future);
            }

            CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
        } finally {
            executor.shutdown();
        }
        logger.info("Processing dicom event queue done");
    }

    @Override
    protected void deleteQueue(EventQueueDTO eventQueue) {
        super.deleteQueue(eventQueue);
        if (!EventType.DICOM_TRANSFER.equals(eventQueue.getType())) {
            return;
        }

        String path = uploadPath + eventQueue.getTransactionId();
        try {
            FileUtil.deleteDirectory(Path.of(path));
            logger.info("Deleted folder {}", path);
        } catch (Exception ex) {
            logger.error("Error deleting folder {}", path, ex);
        }
        // Delete folder
    }
}
