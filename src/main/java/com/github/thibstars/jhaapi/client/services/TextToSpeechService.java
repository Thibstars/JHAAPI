package com.github.thibstars.jhaapi.client.services;

import java.util.Map;

/**
 * Speaks text using a Home Assistant Text To Speech entity.
 */
public interface TextToSpeechService {

    /**
     * Requests speech on a Home Assistant media player.
     *
     * @param textToSpeechEntityId the fully qualified Text To Speech entity ID
     * @param mediaPlayerEntityId the fully qualified media player entity ID
     * @param message the text to speak
     * @throws IllegalArgumentException if an entity ID is invalid or the message is blank
     */
    void speak(String textToSpeechEntityId, String mediaPlayerEntityId, String message);

    /**
     * Requests speech using a voice supported by the selected Text To Speech provider.
     *
     * @param textToSpeechEntityId the fully qualified Text To Speech entity ID
     * @param voice the provider's voice ID (must not be blank)
     * @param mediaPlayerEntityId the fully qualified media player entity ID
     * @param message the text to speak
     * @throws IllegalArgumentException if an entity ID is invalid, the voice is blank, or the message is blank
     */
    default void speak(String textToSpeechEntityId, String voice, String mediaPlayerEntityId, String message) {
        if (voice == null || voice.isBlank()) {
            throw new IllegalArgumentException("Voice must not be blank");
        }
        speak(textToSpeechEntityId, mediaPlayerEntityId, message, Map.of("voice", voice));
    }

    /**
     * Requests speech using options supported by the selected Text To Speech provider.
     *
     * @param textToSpeechEntityId the fully qualified Text To Speech entity ID
     * @param mediaPlayerEntityId the fully qualified media player entity ID
     * @param message the text to speak
     * @param options provider-specific options, such as {@code "voice"} (must not be null)
     * @throws IllegalArgumentException if an entity ID is invalid or the message is blank
     * @throws NullPointerException if options is null
     */
    void speak(String textToSpeechEntityId, String mediaPlayerEntityId, String message, Map<String, ?> options);
}
