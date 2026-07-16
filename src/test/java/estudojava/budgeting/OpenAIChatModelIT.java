package estudojava.budgeting;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@EnabledIfEnvironmentVariable(named = "OPENAI_API_KEY", matches = ".*")
public class OpenAIChatModelIT {

    @Autowired
    OpenAiChatModel openAiChatModel;

    @Test
    void should_receiveResponse_when_chatModelAi_IsCalled() {
        var options = OpenAiChatOptions.builder()
                .model("gpt-4o-mini")
                .temperature(0.8)
                .responseFormat(OpenAiChatModel.ResponseFormat.builder()
                        .type(OpenAiChatModel.ResponseFormat.Type.TEXT)
                        .build())
                .build();

        var response = openAiChatModel.call(new Prompt(
                "Gere um registro de budgeting com data, descricao de gasto, valor em reais e local",
                options));

        assertThat(response).isNotNull();
        System.out.println(response);
    }
}
