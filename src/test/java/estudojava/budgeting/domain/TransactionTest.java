package estudojava.budgeting.domain;

import estudojava.budgeting.domain.exception.InvalidTransactionException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;

class TransactionTest {

    @Test
    void shouldCreateTransactionWithGeneratedId() {
        var transaction = new Transaction(
                "Passei no mercado",
                80000,
                Category.GROCERIES);

        assertThat(transaction.getId()).isNotNull();
        assertThat(transaction.getId().uuid()).isNotNull();
        assertThat(transaction.getDescription()).isEqualTo("Passei no mercado");
        assertThat(transaction.getAmount()).isEqualTo(80000);
        assertThat(transaction.getCategory()).isEqualTo(Category.GROCERIES);
    }

    @Test
    void shouldCreateTransactionWithProvidedId() {
        var transactionId = mock(TransactionId.class);

        var transaction = new Transaction(
                transactionId,
                "Farmacia",
                4590,
                Category.PHARMA);

        assertThat(transaction.getId()).isSameAs(transactionId);
        assertThat(transaction.getDescription()).isEqualTo("Farmacia");
        assertThat(transaction.getAmount()).isEqualTo(4590);
        assertThat(transaction.getCategory()).isEqualTo(Category.PHARMA);
    }

    @Test
    void shouldThrowExceptionWhenProvidedIdIsNull() {
        assertThatThrownBy(() -> new Transaction(
                null,
                "Farmacia",
                4590,
                Category.PHARMA))
                .isInstanceOf(InvalidTransactionException.class)
                .hasMessage("Transaction id cannot be null");
    }

    @Test
    void shouldThrowExceptionWhenGeneratedIdConstructorReceivesZeroAmount() {
        assertThatThrownBy(() -> new Transaction(
                "Sem custo",
                0,
                Category.AUTO))
                .isInstanceOf(InvalidTransactionException.class)
                .hasMessage("Transaction amount must be greater than zero");
    }

    @Test
    void shouldThrowExceptionWhenGeneratedIdConstructorReceivesNegativeAmount() {
        assertThatThrownBy(() -> new Transaction(
                "Estorno",
                -1500,
                Category.GROCERIES))
                .isInstanceOf(InvalidTransactionException.class)
                .hasMessage("Transaction amount must be greater than zero");
    }

    @Test
    void shouldThrowExceptionWhenProvidedIdConstructorReceivesZeroAmount() {
        var transactionId = mock(TransactionId.class);

        assertThatThrownBy(() -> new Transaction(
                transactionId,
                "Sem custo",
                0,
                Category.AUTO))
                .isInstanceOf(InvalidTransactionException.class)
                .hasMessage("Transaction amount must be greater than zero");
    }

    @Test
    void shouldThrowExceptionWhenProvidedIdConstructorReceivesNegativeAmount() {
        var transactionId = mock(TransactionId.class);

        assertThatThrownBy(() -> new Transaction(
                transactionId,
                "Estorno",
                -1500,
                Category.GROCERIES))
                .isInstanceOf(InvalidTransactionException.class)
                .hasMessage("Transaction amount must be greater than zero");
    }

    @Test
    void shouldAllowMaximumLongAmount() {
        var transaction = new Transaction(
                "Maior valor",
                Long.MAX_VALUE,
                Category.AUTO);

        assertThat(transaction.getAmount()).isEqualTo(Long.MAX_VALUE);
    }

    @Test
    void shouldAllowNullDescriptionAndCategoryWhenUsingProvidedIdConstructor() {
        var transactionId = mock(TransactionId.class);

        var transaction = new Transaction(
                transactionId,
                null,
                1000,
                null);

        assertThat(transaction.getId()).isSameAs(transactionId);
        assertThat(transaction.getDescription()).isNull();
        assertThat(transaction.getAmount()).isEqualTo(1000);
        assertThat(transaction.getCategory()).isNull();
    }

    @Test
    void shouldAllowNullDescriptionAndCategoryWhenUsingGeneratedIdConstructor() {
        var transaction = new Transaction(
                null,
                1000,
                null);

        assertThat(transaction.getId()).isNotNull();
        assertThat(transaction.getDescription()).isNull();
        assertThat(transaction.getAmount()).isEqualTo(1000);
        assertThat(transaction.getCategory()).isNull();
    }
}
