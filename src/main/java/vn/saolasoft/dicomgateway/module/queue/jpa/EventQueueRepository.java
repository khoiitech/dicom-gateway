package vn.saolasoft.dicomgateway.module.queue.jpa;

import org.springframework.stereotype.Repository;
import vn.saolasoft.core.domain.repository.RepositoryBase;

@Repository("eventQueueRepository")
public interface EventQueueRepository extends RepositoryBase<EventQueue, Long> {



}
