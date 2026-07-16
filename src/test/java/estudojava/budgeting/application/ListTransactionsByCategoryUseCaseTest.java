package estudojava.budgeting.application;

import estudojava.budgeting.domain.Category;
import estudojava.budgeting.domain.Transaction;
import estudojava.budgeting.domain.TransactionId;
import estudojava.budgeting.domain.TransactionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ListTransactionsByCategoryUseCaseTest {

    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private ListTransactionsByCategoryUseCase useCase;

    @Test
    void shouldListTransactionsByCategory() {
        var firstId = UUID.randomUUID();
        var secondId = UUID.randomUUID();
        var transactions = List.of(
                new Transaction(new TransactionId(firstId), "Farmacia", 4590, Category.PHARMA),
                new Transaction(new TransactionId(secondId), "Remedio", 1500, Category.PHARMA));

        when(transactionRepository.findAllByCategory(Category.PHARMA)).thenReturn(transactions);

        var outputs = useCase.execute(Category.PHARMA);

        assertThat(outputs).hasSize(2);
        assertThat(outputs.getFirst().id()).isEqualTo(firstId.toString());
        assertThat(outputs.getFirst().description()).isEqualTo("Farmacia");
        assertThat(outputs.getFirst().value()).isEqualTo(4590);
        assertThat(outputs.getFirst().category()).isEqualTo("PHARMA");
        assertThat(outputs.get(1).id()).isEqualTo(secondId.toString());
        assertThat(outputs.get(1).description()).isEqualTo("Remedio");
        assertThat(outputs.get(1).value()).isEqualTo(1500);
        assertThat(outputs.get(1).category()).isEqualTo("PHARMA");
        verify(transactionRepository).findAllByCategory(Category.PHARMA);
    }
}
