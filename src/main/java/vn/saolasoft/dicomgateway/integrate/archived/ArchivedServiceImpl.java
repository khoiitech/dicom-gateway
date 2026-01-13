package vn.saolasoft.dicomgateway.integrate.archived;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.util.Pair;
import org.springframework.stereotype.Service;
import org.weasis.dicom.param.DicomNode;
import vn.saolasoft.dicomgateway.integrate.Worker;
import vn.saolasoft.dicomgateway.module.application.dto.ApplicationDTO;
import vn.saolasoft.dicomgateway.module.queue.dto.EventQueueDTO;
import vn.saolasoft.dicomgateway.storescu.CStoreService;
import vn.saolasoft.dicomgateway.util.URIUtil;

import java.net.URI;

@Service("archivedService")
public class ArchivedServiceImpl implements Worker {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final CStoreService cStoreService;

    private final String uploadPath;

    public ArchivedServiceImpl(CStoreService cStoreService,
                               @Value("${dicom.temp.baseDir}") String uploadPath) {
        this.cStoreService = cStoreService;
        this.uploadPath = URIUtil.ensureTrailingSlash(uploadPath);
    }

    public Pair<Boolean, String> process(ApplicationDTO app, EventQueueDTO eventQueue) {
        try {
            URI uri = new URI(app.getUrl());
            DicomNode target = new DicomNode(app.getAeTitle(), uri.getHost(), uri.getPort());
            boolean store = cStoreService.store(uploadPath + eventQueue.getTransactionId(), target);
            return Pair.of(store, "Result " + store);
        } catch (Exception ex) {
            logger.error("Error processing archived service", ex);
            return Pair.of(false, ex.getMessage());
        }
    }

}
