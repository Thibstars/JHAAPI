package com.github.thibstars.jhaapi.client.services;

import java.util.Map;

/**
 * Speaks text using a Home Assistant TTS entity.
 */
public interface TtsService {

    /**
     * Requests speech on a Home Assistant media player.
     *
     * @param ttsEntityId the fully qualified TTS entity ID
     * @param mediaPlayerEntityId the fully qualified media player entity ID
     * @param message the text to speak
     * @throws IllegalArgumentException if an entity ID is invalid or the message is blank
     */
    void speak(String ttsEntityId, String mediaPlayerEntityId, String message);

    /**
     * Requests speech using a voice supported by the selected TTS provider.
     *
     * @param ttsEntityId the fully qualified TTS entity ID
     * @param voice the provider's voice ID (must not be blank)
     * @param mediaPlayerEntityId the fully qualified media player entity ID
     * @param message the text to speak
     * @throws IllegalArgumentException if an entity ID is invalid, the voice is blank, or the message is blank
     */
    default void speak(String ttsEntityId, String voice, String mediaPlayerEntityId, String message) {
        if (voice == null || voice.isBlank()) {
            throw new IllegalArgumentException("Voice must not be blank");
        }
        speak(ttsEntityId, mediaPlayerEntityId, message, Map.of("voice", voice));
    }

    /**
     * Requests speech using options supported by the selected TTS provider.
     *
     * @param ttsEntityId the fully qualified TTS entity ID
     * @param mediaPlayerEntityId the fully qualified media player entity ID
     * @param message the text to speak
     * @param options provider-specific options, such as {@code "voice"} (must not be null)
     * @throws IllegalArgumentException if an entity ID is invalid or the message is blank
     * @throws NullPointerException if options is null
     */
    void speak(String ttsEntityId, String mediaPlayerEntityId, String message, Map<String, ?> options);
}
