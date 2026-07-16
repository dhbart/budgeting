package estudojava.budgeting.application.output;

import estudojava.budgeting.domain.Category;
import estudojava.budgeting.domain.Transaction;
import estudojava.budgeting.domain.TransactionId;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class TransactionOutputTest {

    @Test
    void shouldCreateOutputFromDomainTransaction() {
        var id = UUID.randomUUID();
        var transaction = new Transaction(
                new TransactionId(id),
                "Pedágio",
                2598,
                Category.AUTO);

        var output = TransactionOutput.from(transaction);

        assertThat(output.id()).isEqualTo(id.toString());
        assertThat(output.description()).isEqualTo("Pedágio");
        assertThat(output.category()).isEqualTo(Category.AUTO.name());
        assertThat(output.value()).isEqualTo(2598);

    }

}