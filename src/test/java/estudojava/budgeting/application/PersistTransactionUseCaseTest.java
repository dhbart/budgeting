package estudojava.budgeting.application;

import estudojava.budgeting.application.input.PersistTransactionInput;
import estudojava.budgeting.domain.Category;
import estudojava.budgeting.domain.Transaction;
import estudojava.budgeting.domain.TransactionId;
import estudojava.budgeting.domain.TransactionRepository;
import estudojava.budgeting.domain.exception.InvalidTransactionException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/* ------ Poderia ser dessa forma e utilizando o import import static org.mockito.Mockito.mock;
class PersistTransactionUseCaseTest {
    private final TransactionRepository transactionRepository = mock(TransactionRepository.class);
    private final PersistTransactionUseCase persistTransactionUseCase =
            new PersistTransactionUseCase(transactionRepository);
*/
@ExtendWith(MockitoExtension.class)
class PersistTransactionUseCaseTest {
    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private PersistTransactionUseCase persistTransactionUseCase;
    @Test
    void shouldPersistTransactionAndReturnOutput() {
        var input = new PersistTransactionInput(
                "Passei no mercado e gastei muito",
                80000,
                Category.GROCERIES);

        var savedTransaction = new Transaction(
                new TransactionId(UUID.randomUUID()),
                "Passei no mercado e gastei muito",
                80000,
                Category.GROCERIES);

        when(transactionRepository.save(any(Transaction.class))).thenReturn(savedTransaction);

        var output = persistTransactionUseCase.execute(input);

        assertThat(output.id()).isEqualTo(savedTransaction.getId().uuid().toString());
        assertThat(output.description()).isEqualTo("Passei no mercado e gastei muito");
        assertThat(output.value()).isEqualTo(80000);
        assertThat(output.category()).isEqualTo("GROCERIES");

        verify(transactionRepository).save(any(Transaction.class));
    }

    @Test
    void shouldSendTransactionWithInputDataToRepository() {
        var input = new PersistTransactionInput(
                "Passei no mercado",
                80000,
                Category.GROCERIES);

        var savedTransaction = new Transaction(
                new TransactionId(UUID.randomUUID()),
                "Passei no mercado",
                80000,
                Category.GROCERIES);

        when(transactionRepository.save(any(Transaction.class))).thenReturn(savedTransaction);

        persistTransactionUseCase.execute(input);

        var transactionCaptor = ArgumentCaptor.forClass(Transaction.class);

        verify(transactionRepository).save(transactionCaptor.capture());

        var transactionSentToRepository = transactionCaptor.getValue();

        assertThat(transactionSentToRepository.getDescription()).isEqualTo("Passei no mercado");
        assertThat(transactionSentToRepository.getAmount()).isEqualTo(80000);
        assertThat(transactionSentToRepository.getCategory()).isEqualTo(Category.GROCERIES);
        assertThat(transactionSentToRepository.getId()).isNotNull();
    }

    @Test
    void shouldNotPersistTransactionWhenAmountIsZero() {
        var input = new PersistTransactionInput(
                "Sem custo",
                0,
                Category.AUTO);

        assertThatThrownBy(() -> persistTransactionUseCase.execute(input))
                .isInstanceOf(InvalidTransactionException.class)
                .hasMessage("Transaction amount must be greater than zero");

        verify(transactionRepository, never()).save(any(Transaction.class));
    }

    @Test
    void shouldNotPersistTransactionWhenAmountIsNegative() {
        var input = new PersistTransactionInput(
                "Estorno",
                -1500,
                Category.GROCERIES);

        assertThatThrownBy(() -> persistTransactionUseCase.execute(input))
                .isInstanceOf(InvalidTransactionException.class)
                .hasMessage("Transaction amount must be greater than zero");

        verify(transactionRepository, never()).save(any(Transaction.class));
    }
}
