package com.github.thibstars.jhaapi.client.services;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.github.thibstars.jhaapi.Configuration;

/**
 * Uses Home Assistant's TTS action to request speech and playback.
 */
public class TtsServiceImpl implements TtsService {

    private final ServiceService serviceService;

    public TtsServiceImpl(Configuration configuration) {
        this(new ServiceServiceImpl(configuration));
    }

    public TtsServiceImpl(ServiceService serviceService) {
        this.serviceService = java.util.Objects.requireNonNull(serviceService, "serviceService");
    }

    @Override
    public void speak(String ttsEntityId, String mediaPlayerEntityId, String message) {
        validateEntityId(ttsEntityId, "tts");
        validateEntityId(mediaPlayerEntityId, "media_player");
        if (message == null || message.isBlank()) {
            throw new IllegalArgumentException("Message must not be blank");
        }

        serviceService.callService("tts", "speak", new SpeakData(ttsEntityId, mediaPlayerEntityId, message));
    }

    private static void validateEntityId(String entityId, String domain) {
        if (entityId == null || !entityId.matches(domain + "\\.[a-z0-9_]+")) {
            throw new IllegalArgumentException("Expected a valid " + domain + " entity ID");
        }
    }

    private record SpeakData(
            @JsonProperty("entity_id") String entityId,
            @JsonProperty("media_player_entity_id") String mediaPlayerEntityId,
            String message
    ) {}
}
