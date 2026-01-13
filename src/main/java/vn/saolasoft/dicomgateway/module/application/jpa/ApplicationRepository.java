package vn.saolasoft.dicomgateway.module.application.jpa;

import org.springframework.stereotype.Repository;
import vn.saolasoft.core.domain.repository.RepositoryBase;

import java.util.List;

@Repository("applicationRepository")
public interface ApplicationRepository extends RepositoryBase<Application, Long> {

    List<Application> findAllByEnabledTrue();

}
