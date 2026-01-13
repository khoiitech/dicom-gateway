package vn.saolasoft.dicomgateway.module.transaction.service;

import org.springframework.stereotype.Service;
import vn.saolasoft.core.application.dto.CreateInput;
import vn.saolasoft.core.application.exception.AppException;
import vn.saolasoft.core.application.service.caching.AuditedCrudServiceWithCacheImpl;
import vn.saolasoft.dicomgateway.module.transaction.dto.TransactionDTO;
import vn.saolasoft.dicomgateway.module.transaction.jpa.Transaction;
import vn.saolasoft.dicomgateway.module.transaction.jpa.TransactionRepository;
import vn.saolasoft.dicomgateway.module.transaction.service.cache.TransactionCache;
import vn.saolasoft.dicomgateway.util.Caller;

@Service("transactionService")
public class TransactionServiceImpl extends AuditedCrudServiceWithCacheImpl<TransactionDTO, Transaction, String, Caller, Long> implements TransactionService {

    private final TransactionRepository transactionRepository;

    private final TransactionCache transactionCache;

    protected TransactionServiceImpl(TransactionRepository transactionRepository, TransactionCache transactionCache) {
        super(transactionRepository, Transaction.class, transactionCache);
        this.transactionRepository = transactionRepository;
        this.transactionCache = transactionCache;
    }

    @Override
    public TransactionDTO mapToEntityDto(Transaction transaction) {
        return new TransactionDTO(transaction);
    }

    @Override
    public TransactionDTO create(CreateInput<Transaction> dto, Caller user) throws AppException {
        TransactionDTO transactionDTO = super.create(dto, user);
        // Save in cache
        transactionCache.put(transactionDTO.getId(), transactionDTO);
        return transactionDTO;
    }
}
