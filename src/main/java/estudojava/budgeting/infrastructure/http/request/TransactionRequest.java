package estudojava.budgeting.infrastructure.http.request;

import estudojava.budgeting.application.input.PersistTransactionInput;
import estudojava.budgeting.domain.Category;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record TransactionRequest(
        @NotBlank(message = "Description is required")
        String description,

        @NotNull(message = "Category is required")
        Category category,

        @Positive(message = "Amount must be greater than zero")
        long amount) {
    public PersistTransactionInput toInput() {
        return new PersistTransactionInput(description, amount, category);
    }
}
