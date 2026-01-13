package vn.saolasoft.dicomgateway.module.application.service.cache;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;
import vn.saolasoft.core.application.dto.caching.EntityCache;
import vn.saolasoft.dicomgateway.module.application.dto.ApplicationDTO;

@Component("applicationCache")
public class ApplicationCache extends EntityCache<ApplicationDTO, Long> {

    private static final String CACHE_NAME = "applicationCache";

    @Override
    public String getCacheName() {
        return CACHE_NAME;
    }

    @Override
    @Cacheable(value = CACHE_NAME, key = "#id", unless = "#result == null")
    public ApplicationDTO get(Long id) {
        return super.get(id);
    }

    @Override
    @CachePut(value = CACHE_NAME, key = "#id", unless = "#result == null")
    public ApplicationDTO put(Long id, ApplicationDTO applicationDTO) {
        return super.put(id, applicationDTO);
    }

    @Override
    @CacheEvict(value = CACHE_NAME, key = "#id")
    public void remove(Long id) {
        super.remove(id);
    }

    @Override
    @CacheEvict(value = CACHE_NAME, allEntries = true)
    public void clear() {
        super.clear();
    }
}
