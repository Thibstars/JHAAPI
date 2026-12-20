package com.github.thibstars.jhaapi.client.services;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.github.thibstars.jhaapi.Configuration;
import com.github.thibstars.jhaapi.client.services.response.Service;
import com.github.thibstars.jhaapi.internal.BaseService;
import com.github.thibstars.jhaapi.internal.exceptions.ClientException;

import java.util.Map;
import java.util.Objects;

/**
 * Uses Home Assistant's Text To Speech action to request speech and playback.
 */
public class TextToSpeechServiceImpl extends BaseService<Service> implements TextToSpeechService {

    public TextToSpeechServiceImpl(Configuration configuration) {
        super(configuration, "services", Service.class);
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
        callService("tts", "speak", new SpeakData(textToSpeechEntityId, mediaPlayerEntityId, message, options));
    }
    
    public void callService(String domain, String service, Object serviceData) {
        try {
        	post("/" + domain + "/" + service, getConfiguration().getObjectMapper().writeValueAsString(serviceData));
        } catch (JsonProcessingException e) {
            throw new ClientException("Unable to serialize service data.", e);
        }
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
