package estudojava.budgeting.infrastructure.http.exception;

import estudojava.budgeting.domain.exception.InvalidTransactionException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpServletRequest;

import static org.assertj.core.api.Assertions.assertThat;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void shouldReturnBadRequestWhenDomainExceptionOccurs() {
        var request = new MockHttpServletRequest();
        request.setRequestURI("/transactions");

        var response = handler.handleDomainException(
                new InvalidTransactionException("Transaction amount must be greater than zero"),
                request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().status()).isEqualTo(400);
        assertThat(response.getBody().error()).isEqualTo("Bad Request");
        assertThat(response.getBody().message()).isEqualTo("Transaction amount must be greater than zero");
        assertThat(response.getBody().path()).isEqualTo("/transactions");
        assertThat(response.getBody().timestamp()).isNotNull();
    }
}
