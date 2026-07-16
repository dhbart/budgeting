package estudojava.budgeting;

import org.jspecify.annotations.NonNull;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.ai.audio.transcription.AudioTranscriptionPrompt;
import org.springframework.ai.openai.OpenAiAudioTranscriptionModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ClassPathResource;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@EnabledIfEnvironmentVariable(named = "OPENAI_API_KEY", matches = ".+")
public class OpenAiTranscriptionModelIT {
    @Autowired
    OpenAiAudioTranscriptionModel openAiTranscriptionModel;

    @ParameterizedTest
    @CsvSource({
            "recording-1.m4a, 80 reais|oitenta reais|R$ 80,00",
            "recording-2.m4a, 40 reais|quarenta reais|R$ 40,00",
            "recording-3.m4a, 120 reais|cento e vinte reais|R$ 120,00",
            "recording-4.m4a, 90 reais|noventa reais|R$ 90,00",
            "recording-5.m4a, 200 reais|duzentos reais|R$ 200,00",
            "recording-6.m4a, 60 reais|sessenta reais|R$ 60,00"
    })
    public void should_containExpectedKeywords_when_audioFilesAreProcessed(String fileName, @NonNull String expectedKeywords) {
        var recording = new ClassPathResource("audio/" + fileName);

        var response = openAiTranscriptionModel.call(new AudioTranscriptionPrompt(recording))
                .getResult()
                .getOutput()
                .toLowerCase();

        assertThat(expectedKeywords.split("\\|"))
                .anySatisfy(expectedKeyword ->
                        assertThat(response).contains(expectedKeyword.toLowerCase().trim()));

        System.out.println(response);
    }
}
