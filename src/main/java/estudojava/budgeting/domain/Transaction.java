package estudojava.budgeting.domain;

import estudojava.budgeting.domain.exception.InvalidTransactionException;
import lombok.Getter;

@Getter
public class Transaction {
    private final TransactionId id;
    private final String description;
    private final long amount;
    private final Category category;

    public Transaction(TransactionId id, String description, long amount, Category category) {
        if (id == null) {
            throw new InvalidTransactionException("Transaction id cannot be null");
        }

        if (amount <= 0) {
            throw new InvalidTransactionException("Transaction amount must be greater than zero");
        }

        this.id = id;
        this.description = description;
        this.amount = amount;
        this.category = category;
    }

    public Transaction(String description, long amount, Category category) {
        this(new TransactionId(), description, amount, category);
    }
}
