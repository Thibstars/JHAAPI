package com.github.thibstars.jhaapi.client.services;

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
}
