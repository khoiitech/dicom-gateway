package vn.saolasoft.dicomgateway.module.queue.service;

import vn.saolasoft.core.application.service.AuditedCrudService;
import vn.saolasoft.dicomgateway.module.queue.dto.EventQueueDTO;
import vn.saolasoft.dicomgateway.module.queue.jpa.EventQueue;
import vn.saolasoft.dicomgateway.util.Caller;

public interface EventQueueService extends AuditedCrudService<EventQueueDTO, EventQueue, Long, Caller, Long> {
}
