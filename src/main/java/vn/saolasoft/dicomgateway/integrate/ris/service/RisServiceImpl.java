package vn.saolasoft.dicomgateway.integrate.ris.service;

import feign.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.util.Pair;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import vn.saolasoft.dicomgateway.integrate.Worker;
import vn.saolasoft.dicomgateway.integrate.ris.dto.StoreStudyDTO;
import vn.saolasoft.dicomgateway.integrate.ris.proxy.RisProxy;
import vn.saolasoft.dicomgateway.module.application.dto.ApplicationDTO;
import vn.saolasoft.dicomgateway.module.queue.dto.EventQueueDTO;
import vn.saolasoft.dicomgateway.util.ObjectMapperUtil;

import java.net.URI;

@Service("risService")
public class RisServiceImpl implements Worker {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final RisProxy risProxy;

    public RisServiceImpl(RisProxy risProxy) {
        this.risProxy = risProxy;
    }

    @Override
    public Pair<Boolean, String> process(ApplicationDTO app, EventQueueDTO eventQueue) {
        try {
            if (eventQueue.getPayload() == null) {
                logger.error("[Transaction-{}] QueueID-{} Payload is null", eventQueue.getTransactionId(), eventQueue.getId());
                return Pair.of(false, "Payload is null");
            }
            StoreStudyDTO request = ObjectMapperUtil.getInstance().fromJson(eventQueue.getPayload(), StoreStudyDTO.class);
            if (request == null) {
                logger.error("[Transaction-{}] QueueID-{} Read Payload is null", eventQueue.getTransactionId(), eventQueue.getId());
                return Pair.of(false, "Payload is null");
            }
            Response response = risProxy.sendStudy(new URI(app.getUrl()), app.getAuthentication(), request);
            int status = response.status();
            response.close();
            logger.info("[Transaction-{}] QueueID-{} Send to RIS response status {}", eventQueue.getTransactionId(), eventQueue.getId(), status);
            return Pair.of(HttpStatus.valueOf(status).is2xxSuccessful(), "Response status " + status);
        } catch (Exception ex) {
            logger.error("[Transaction-{}] QueueID-{} Error processing ris service", eventQueue.getTransactionId(), eventQueue.getId(), ex);
            return Pair.of(false, ex.getMessage());
        }
    }
}
