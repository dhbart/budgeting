package estudojava.budgeting.infrastructure.http.response;

import estudojava.budgeting.application.output.TransactionOutput;
import estudojava.budgeting.domain.Category;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class TransactionResponseTest {

    @Test
    void shouldCreateResponseFromTransactionOutput() {
        var id = UUID.randomUUID().toString();
        var output = new TransactionOutput(id, "Mercado", Category.GROCERIES.name(), 77.58);

        var response = TransactionResponse.from(output);

        assertThat(response.id()).isEqualTo(id);
        assertThat(response.description()).isEqualTo("Mercado");
        assertThat(response.amount()).isEqualTo(77.58);
        assertThat(response.category()).isEqualTo("GROCERIES");

    }
}