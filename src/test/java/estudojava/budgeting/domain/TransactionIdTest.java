package estudojava.budgeting.domain;

import estudojava.budgeting.domain.exception.InvalidTransactionException;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TransactionIdTest {

    @Test
    void shouldCreateTransactionIdWithGeneratedUuid() {
        var transactionId = new TransactionId();

        assertThat(transactionId.uuid()).isNotNull();
    }

    @Test
    void shouldCreateTransactionIdWithProvidedUuid() {
        var uuid = UUID.randomUUID();

        var transactionId = new TransactionId(uuid);

        assertThat(transactionId.uuid()).isEqualTo(uuid);
    }

    @Test
    void shouldThrowExceptionWhenUuidIsNull() {
        assertThatThrownBy(() -> new TransactionId(null))
                .isInstanceOf(InvalidTransactionException.class)
                .hasMessage("Transaction id uuid cannot be null");
    }
}
