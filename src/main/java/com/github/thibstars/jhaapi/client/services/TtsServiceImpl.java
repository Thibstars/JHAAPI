package com.github.thibstars.jhaapi.client.services;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.github.thibstars.jhaapi.Configuration;
import java.util.Map;
import java.util.Objects;

/**
 * Uses Home Assistant's TTS action to request speech and playback.
 */
public class TtsServiceImpl implements TtsService {

    private final ServiceService serviceService;

    public TtsServiceImpl(Configuration configuration) {
        this(new ServiceServiceImpl(configuration));
    }

    public TtsServiceImpl(ServiceService serviceService) {
        this.serviceService = Objects.requireNonNull(serviceService, "serviceService");
    }

    @Override
    public void speak(String ttsEntityId, String mediaPlayerEntityId, String message) {
        speakInternal(ttsEntityId, mediaPlayerEntityId, message, null);
    }

    @Override
    public void speak(String ttsEntityId, String mediaPlayerEntityId, String message, Map<String, ?> options) {
        speakInternal(ttsEntityId, mediaPlayerEntityId, message, Objects.requireNonNull(options, "options"));
    }

    private void speakInternal(String ttsEntityId, String mediaPlayerEntityId, String message, Map<String, ?> options) {
        validateEntityId(ttsEntityId, "tts");
        validateEntityId(mediaPlayerEntityId, "media_player");
        if (message == null || message.isBlank()) {
            throw new IllegalArgumentException("Message must not be blank");
        }

        serviceService.callService("tts", "speak", new SpeakData(ttsEntityId, mediaPlayerEntityId, message, options));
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
