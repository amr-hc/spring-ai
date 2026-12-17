package com.ai.amrai.controller;

import com.openai.models.audio.AudioResponseFormat;
import org.springframework.ai.audio.transcription.AudioTranscriptionPrompt;
import org.springframework.ai.audio.transcription.TranscriptionModel;
import org.springframework.ai.audio.tts.TextToSpeechModel;
import org.springframework.ai.audio.tts.TextToSpeechOptions;
import org.springframework.ai.audio.tts.TextToSpeechPrompt;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.image.ImageModel;
import org.springframework.ai.image.ImagePrompt;
import org.springframework.ai.openai.OpenAiAudioSpeechOptions;
import org.springframework.ai.openai.OpenAiAudioTranscriptionOptions;
import org.springframework.ai.openai.OpenAiImageOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@RestController
@RequestMapping("/api")
public class MediaController {

    private final TranscriptionModel transcriptionModel;
    private final TextToSpeechModel textToSpeechModel;
    private final ImageModel imageModel;
    private final ChatClient chatClient;
    private final Resource audioFile;

    public MediaController(TranscriptionModel transcriptionModel,
                           TextToSpeechModel textToSpeechModel,
                           ImageModel imageModel,
                           ChatClient.Builder chatClientBuilder,
                           @Value("classpath:SpringAI.mp3") Resource audioFile) {
        this.transcriptionModel = transcriptionModel;
        this.textToSpeechModel = textToSpeechModel;
        this.imageModel = imageModel;
        this.chatClient = chatClientBuilder.clone()
                .defaultSystem("Answer briefly in the speaker's language and dialect. Use plain, natural speech without Markdown.")
                .build();
        this.audioFile = audioFile;
    }

    @PostMapping(value = "/voice-chat", consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = "audio/mpeg")
    public byte[] voiceChat(@RequestPart("file") MultipartFile file) {
        String transcript = transcriptionModel.transcribe(file.getResource());
        String reply = chatClient.prompt().user(transcript).call().content();
        return textToSpeechModel.call(reply);
    }

    @GetMapping(value = "/transcribe", produces = MediaType.TEXT_PLAIN_VALUE)
    public String transcribe() {
        var prompt = new AudioTranscriptionPrompt(audioFile);
        return transcriptionModel.call(prompt).getResult().getOutput();
    }

    @GetMapping(value = "/transcribe-options", produces = "text/vtt;charset=UTF-8")
    public String transcribeWithOptions() {
        var options = OpenAiAudioTranscriptionOptions.builder()
                .prompt("Talking about Spring AI")
                .language("en")
                .temperature(0.5f)
                .responseFormat(AudioResponseFormat.VTT)
                .build();
        var prompt = new AudioTranscriptionPrompt(audioFile, options);
        return transcriptionModel.call(prompt).getResult().getOutput();
    }

    @GetMapping(value = "/speech", produces = MediaType.TEXT_PLAIN_VALUE)
    public String speech(@RequestParam("message") String message) throws IOException {
        requireMessage(message);
        return saveSpeech("output.mp3", textToSpeechModel.call(message));
    }

    @GetMapping(value = "/speech-options", produces = MediaType.TEXT_PLAIN_VALUE)
    public String speechWithOptions(@RequestParam("message") String message) throws IOException {
        requireMessage(message);
        var options = TextToSpeechOptions.builder()
                .voice(OpenAiAudioSpeechOptions.Voice.NOVA.getValue())
                .speed(2.0)
                .format(OpenAiAudioSpeechOptions.AudioResponseFormat.MP3.getValue())
                .build();
        var response = textToSpeechModel.call(new TextToSpeechPrompt(message, options));
        return saveSpeech("speech-options.mp3", response.getResult().getOutput());
    }

    private String saveSpeech(String filename, byte[] audio) throws IOException {
        Path path = Path.of(filename).toAbsolutePath();
        Files.write(path, audio);
        return "MP3 saved successfully to " + path;
    }

    @GetMapping(value = "/image", produces = MediaType.TEXT_PLAIN_VALUE)
    public String image(@RequestParam("message") String message) {
        requireMessage(message);
        return generateImage(new ImagePrompt(message));
    }

    @GetMapping(value = "/image-options", produces = MediaType.TEXT_PLAIN_VALUE)
    public String imageWithOptions(@RequestParam("message") String message) {
        requireMessage(message);
        var options = OpenAiImageOptions.builder()
                .n(1)
                .model("gpt-image-2")
                .build();
        return generateImage(new ImagePrompt(message, options));
    }

    private String generateImage(ImagePrompt prompt) {
        var result = imageModel.call(prompt).getResult();
        String base64 = result == null ? null : result.getOutput().getB64Json();
        if (base64 == null || base64.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "No Base64 image returned");
        }
        return base64;
    }

    private void requireMessage(String message) {
        if (message.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Message must not be blank");
        }
    }
}
