package estudojava.budgeting.infrastructure.http.request;

import estudojava.budgeting.domain.Category;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;

class TransactionRequestTest {

    @Test
    void shouldCreateInputFromRequest() {
        var request = new TransactionRequest("Passada na farmacia",
                                            Category.PHARMA,
                                     8845);

        var input = request.toInput();

        assertThat(input.description()).isEqualTo("Passada na farmacia");
        assertThat(input.amount()).isEqualTo(8845);
        assertThat(input.category()).isEqualTo(Category.PHARMA);
    }

    @Test
    void shouldValidateRequiredDescription() {
        var request = new TransactionRequest("",
                                            Category.PHARMA,
                                     8845);

        var violations = validate(request);

        assertThat(violations)
                .extracting(violation -> violation.getPropertyPath().toString())
                .contains("description");
    }

    @Test
    void shouldValidateRequiredCategory() {
        var request = new TransactionRequest("Passada na farmacia",
                                            null,
                                     8845);

        var violations = validate(request);

        assertThat(violations)
                .extracting(violation -> violation.getPropertyPath().toString())
                .contains("category");
    }

    @Test
    void shouldValidatePositiveAmount() {
        var request = new TransactionRequest("Passada na farmacia",
                                            Category.PHARMA,
                                     0);

        var violations = validate(request);

        assertThat(violations)
                .extracting(violation -> violation.getPropertyPath().toString())
                .contains("amount");
    }

    private static ConstraintViolation<?>[] validate(TransactionRequest request) {
        try (var validatorFactory = Validation.buildDefaultValidatorFactory()) {
            return validatorFactory.getValidator().validate(request).toArray(ConstraintViolation[]::new);
        }
    }

}
