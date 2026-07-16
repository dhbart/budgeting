package estudojava.budgeting.domain;

import estudojava.budgeting.domain.exception.InvalidTransactionException;

import java.util.UUID;

public record TransactionId(UUID uuid) {
    public TransactionId {
        if (uuid == null) {
            throw new InvalidTransactionException("Transaction id uuid cannot be null");
        }
    }

    public TransactionId() {
        this(UUID.randomUUID());
    }
}
