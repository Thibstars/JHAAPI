package com.github.thibstars.jhaapi.client.services;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.github.thibstars.jhaapi.Configuration;
import java.util.Map;
import java.util.Objects;

/**
 * Uses Home Assistant's Text To Speech action to request speech and playback.
 */
public class TextToSpeechServiceImpl implements TextToSpeechService {

    private final ServiceService serviceService;

    public TextToSpeechServiceImpl(Configuration configuration) {
        this(new ServiceServiceImpl(configuration));
    }

    public TextToSpeechServiceImpl(ServiceService serviceService) {
        this.serviceService = Objects.requireNonNull(serviceService, "serviceService");
    }

    @Override
    public void speak(String textToSpeechEntityId, String mediaPlayerEntityId, String message) {
        speakInternal(textToSpeechEntityId, mediaPlayerEntityId, message, null);
    }

    @Override
    public void speak(String textToSpeechEntityId, String mediaPlayerEntityId, String message, Map<String, ?> options) {
        speakInternal(textToSpeechEntityId, mediaPlayerEntityId, message, Objects.requireNonNull(options, "options"));
    }

    private void speakInternal(String textToSpeechEntityId, String mediaPlayerEntityId, String message, Map<String, ?> options) {
        validateEntityId(textToSpeechEntityId, "tts");
        validateEntityId(mediaPlayerEntityId, "media_player");
        if (message == null || message.isBlank()) {
            throw new IllegalArgumentException("Message must not be blank");
        }

        serviceService.callService("tts", "speak", new SpeakData(textToSpeechEntityId, mediaPlayerEntityId, message, options));
    }

    private static void validateEntityId(String entityId, String domain) {
        if (entityId == null || !entityId.matches(domain + "\\.[a-z0-9_]+")) {
            throw new IllegalArgumentException("Expected a valid " + domain + " entity ID");
        }
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private record SpeakData(
            @JsonProperty("entity_id") String entityId,
            @JsonProperty("media_player_entity_id") String mediaPlayerEntityId,
            String message,
            Map<String, ?> options
    ) {}
}
