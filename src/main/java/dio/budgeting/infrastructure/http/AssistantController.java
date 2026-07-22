package dio.budgeting.infrastructure.http;

import org.springframework.ai.audio.transcription.AudioTranscriptionPrompt;
import org.springframework.ai.audio.transcription.AudioTranscriptionResponse;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.OpenAiAudioTranscriptionModel;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

/**
 * Entry point for the "intelligent" flow described in the challenge:
 * 1) receive audio -> 2) transcribe -> 3) let the model pick a tool -> 4) return the answer.
 * /command accepts plain text directly, useful for testing without recording audio.
 * /voice-command accepts an audio file and transcribes it before doing the same thing.
 */
@RestController
@RequestMapping("/api/assistant")
public class AssistantController {

    private final ChatClient chatClient;
    private final OpenAiAudioTranscriptionModel transcriptionModel;

    public AssistantController(ChatClient chatClient, OpenAiAudioTranscriptionModel transcriptionModel) {
        this.chatClient = chatClient;
        this.transcriptionModel = transcriptionModel;
    }

    @PostMapping("/command")
    public AssistantResponse command(@RequestBody AssistantRequest request) {
        String answer = chatClient.prompt()
                .user(request.message())
                .call()
                .content();
        return new AssistantResponse(answer);
    }

    @PostMapping(value = "/voice-command", consumes = "multipart/form-data")
    public AssistantResponse voiceCommand(@RequestParam("audio") MultipartFile audio) throws IOException {
        var resource = new ByteArrayResource(audio.getBytes()) {
            @Override
            public String getFilename() {
                return audio.getOriginalFilename();
            }
        };

        AudioTranscriptionResponse transcription = transcriptionModel.call(new AudioTranscriptionPrompt(resource));
        String transcript = transcription.getResult().getOutput();

        String answer = chatClient.prompt()
                .user(transcript)
                .call()
                .content();

        return new AssistantResponse(answer);
    }

    public record AssistantRequest(String message) {
    }

    public record AssistantResponse(String answer) {
    }
}
