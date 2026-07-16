package estudojava.budgeting.infrastructure.persistence.entity;

import estudojava.budgeting.domain.Category;
import estudojava.budgeting.domain.Transaction;
import estudojava.budgeting.domain.TransactionId;
import estudojava.budgeting.domain.exception.InvalidTransactionException;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TransactionEntityTest {

    @Test
    void shouldCreateEntityFromDomainTransaction() {
        var id = UUID.randomUUID();
        var transaction = new Transaction(
                new TransactionId(id),
                "Farmacia",
                4590,
                Category.PHARMA);

        var entity = TransactionEntity.from(transaction);

        assertThat(entity.getId()).isEqualTo(id);
        assertThat(entity.getDescription()).isEqualTo("Farmacia");
        assertThat(entity.getAmount()).isEqualTo(4590);
        assertThat(entity.getCategory()).isEqualTo(Category.PHARMA);
    }

    @Test
    void shouldCreateDomainTransactionFromEntity() {
        var id = UUID.randomUUID();
        var entity = new TransactionEntity(
                id,
                "Mercado",
                10000,
                Category.GROCERIES);

        var transaction = entity.toDomain();

        assertThat(transaction.getId()).isEqualTo(new TransactionId(id));
        assertThat(transaction.getDescription()).isEqualTo("Mercado");
        assertThat(transaction.getAmount()).isEqualTo(10000);
        assertThat(transaction.getCategory()).isEqualTo(Category.GROCERIES);
    }

    @Test
    void shouldThrowExceptionWhenEntityIdIsNull() {
        var entity = new TransactionEntity(
                null,
                "Mercado",
                10000,
                Category.GROCERIES);

        assertThatThrownBy(entity::toDomain)
                .isInstanceOf(InvalidTransactionException.class)
                .hasMessage("Transaction id uuid cannot be null");
    }

    @Test
    void shouldThrowExceptionWhenEntityAmountIsZero() {
        var entity = new TransactionEntity(
                UUID.randomUUID(),
                "Sem custo",
                0,
                Category.AUTO);

        assertThatThrownBy(entity::toDomain)
                .isInstanceOf(InvalidTransactionException.class)
                .hasMessage("Transaction amount must be greater than zero");
    }

    @Test
    void shouldThrowExceptionWhenEntityAmountIsNegative() {
        var entity = new TransactionEntity(
                UUID.randomUUID(),
                "Estorno",
                -1500,
                Category.GROCERIES);

        assertThatThrownBy(entity::toDomain)
                .isInstanceOf(InvalidTransactionException.class)
                .hasMessage("Transaction amount must be greater than zero");
    }
}
