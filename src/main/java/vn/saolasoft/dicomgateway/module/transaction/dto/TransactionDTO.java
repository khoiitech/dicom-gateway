package vn.saolasoft.dicomgateway.module.transaction.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import vn.saolasoft.core.application.dto.CreateInput;
import vn.saolasoft.core.application.dto.EntityDto;
import vn.saolasoft.core.application.dto.UpdateInput;
import vn.saolasoft.dicomgateway.module.transaction.jpa.Transaction;

@Getter
@Setter
@NoArgsConstructor
public class TransactionDTO extends EntityDto<String> implements CreateInput<Transaction>, UpdateInput<Transaction> {

    private String payload;

    public TransactionDTO(Transaction transaction) {
        if (transaction == null) return;
        setId(transaction.getId());
        setPayload(transaction.getPayload());
    }

    @Override
    public Transaction mapToEntity() {
        Transaction transaction = new Transaction();
        transaction.setId(getId());
        transaction.setPayload(payload);
        return transaction;
    }

    @Override
    public boolean mapToEntity(Transaction transaction) {
        return false;
    }
}
