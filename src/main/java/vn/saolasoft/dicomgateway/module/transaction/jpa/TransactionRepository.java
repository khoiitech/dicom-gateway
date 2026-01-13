package vn.saolasoft.dicomgateway.module.transaction.jpa;

import org.springframework.stereotype.Repository;
import vn.saolasoft.core.domain.repository.RepositoryBase;

@Repository("transactionRepository")
public interface TransactionRepository extends RepositoryBase<Transaction, String> {
}
