package estudojava.budgeting.infrastructure.persistence.repository;

import estudojava.budgeting.domain.Category;
import estudojava.budgeting.domain.Transaction;
import estudojava.budgeting.domain.TransactionId;
import estudojava.budgeting.infrastructure.persistence.entity.TransactionEntity;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class JpaTransactionRepositoryTest {
    private final TransactionEntityRepository transactionEntityRepository = mock(TransactionEntityRepository.class);
    private final JpaTransactionRepository repository = new JpaTransactionRepository(transactionEntityRepository);

    @Test
    void save() {
        var transactionId = new TransactionId(UUID.randomUUID());
        var transaction = new Transaction(transactionId, "Descricao teste", 100000, Category.PHARMA);
        var savedEntity = TransactionEntity.from(transaction);

        when(transactionEntityRepository.save(any(TransactionEntity.class))).thenReturn(savedEntity);

        var savedTransaction = repository.save(transaction);

        assertThat(savedTransaction.getId()).isEqualTo(transactionId);
        assertThat(savedTransaction.getDescription()).isEqualTo("Descricao teste");
        assertThat(savedTransaction.getAmount()).isEqualTo(100000);
        assertThat(savedTransaction.getCategory()).isEqualTo(Category.PHARMA);
        verify(transactionEntityRepository).save(TransactionEntity.from(transaction));
    }

    @Test
    void findAllByCategory() {
        var transaction = new Transaction(
                new TransactionId(UUID.randomUUID()),
                "Farmacia",
                4590,
                Category.PHARMA);
        var entity = TransactionEntity.from(transaction);

        when(transactionEntityRepository.findAllByCategory(Category.PHARMA)).thenReturn(List.of(entity));

        var transactions = repository.findAllByCategory(Category.PHARMA);

        assertThat(transactions).hasSize(1);
        assertThat(transactions.getFirst().getId()).isEqualTo(transaction.getId());
        assertThat(transactions.getFirst().getDescription()).isEqualTo("Farmacia");
        assertThat(transactions.getFirst().getAmount()).isEqualTo(4590);
        assertThat(transactions.getFirst().getCategory()).isEqualTo(Category.PHARMA);
        verify(transactionEntityRepository).findAllByCategory(Category.PHARMA);
    }
}
