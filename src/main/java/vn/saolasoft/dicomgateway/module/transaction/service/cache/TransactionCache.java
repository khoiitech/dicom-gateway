package vn.saolasoft.dicomgateway.module.transaction.service.cache;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;
import vn.saolasoft.core.application.dto.caching.EntityCache;
import vn.saolasoft.dicomgateway.module.transaction.dto.TransactionDTO;

@Component("transactionCache")
public class TransactionCache extends EntityCache<TransactionDTO, String> {

    private static final String CACHE_NAME = "transactionCache";

    @Override
    public String getCacheName() {
        return CACHE_NAME;
    }

    @Override
    @Cacheable(value = CACHE_NAME, key = "#id", unless = "#result == null")
    public TransactionDTO get(String id) {
        return super.get(id);
    }

    @Override
    @CachePut(value = CACHE_NAME, key = "#id", unless = "#result == null")
    public TransactionDTO put(String id, TransactionDTO transactionDTO) {
        return super.put(id, transactionDTO);
    }

    @Override
    @CacheEvict(value = CACHE_NAME, key = "#id")
    public void remove(String id) {
        super.remove(id);
    }

    @Override
    @CacheEvict(value = CACHE_NAME, allEntries = true)
    public void clear() {
        super.clear();
    }
}
