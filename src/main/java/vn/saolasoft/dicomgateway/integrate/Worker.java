package vn.saolasoft.dicomgateway.integrate;

import org.springframework.data.util.Pair;
import vn.saolasoft.dicomgateway.module.application.dto.ApplicationDTO;
import vn.saolasoft.dicomgateway.module.queue.dto.EventQueueDTO;

public interface Worker {

    Pair<Boolean, String> process(ApplicationDTO app, EventQueueDTO eventQueue);

}
