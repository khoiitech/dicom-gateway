package vn.saolasoft.dicomgateway.module.transaction.service;

import vn.saolasoft.core.application.service.AuditedCrudService;
import vn.saolasoft.dicomgateway.module.transaction.dto.TransactionDTO;
import vn.saolasoft.dicomgateway.module.transaction.jpa.Transaction;
import vn.saolasoft.dicomgateway.util.Caller;

public interface TransactionService extends AuditedCrudService<TransactionDTO, Transaction, String, Caller, Long> {
}
