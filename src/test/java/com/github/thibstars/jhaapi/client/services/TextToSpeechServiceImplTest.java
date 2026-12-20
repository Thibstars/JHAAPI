package com.github.thibstars.jhaapi.client.services;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.thibstars.jhaapi.Configuration;
import com.github.thibstars.jhaapi.internal.exceptions.ClientException;
import java.io.IOException;
import java.net.URI;
import java.util.Map;
import okhttp3.Call;
import okhttp3.Request;
import okhttp3.Response;
import okio.Buffer;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

class TextToSpeechServiceImplTest {

    @Test
    void sendsSpeechRequestWithExactJson() throws IOException {
        Configuration configuration = Mockito.mock(Configuration.class, Mockito.RETURNS_DEEP_STUBS);
        ObjectMapper mapper = new ObjectMapper();
        Mockito.when(configuration.getObjectMapper()).thenReturn(mapper);
        Mockito.when(configuration.getBaseUrl()).thenReturn(URI.create("http://homeassistant:8123/api").toURL());
        Call call = Mockito.mock(Call.class);
        Response response = Mockito.mock(Response.class);
        Mockito.when(response.isSuccessful()).thenReturn(true);
        Mockito.when(call.execute()).thenReturn(response);
        Mockito.when(configuration.getOkHttpClient().newCall(Mockito.any(Request.class))).thenReturn(call);

        String message = "Say \"hello\"\nagain";
        new TextToSpeechServiceImpl(configuration).speak("tts.piper", "media_player.kitchen", message);

        ArgumentCaptor<Request> captor = ArgumentCaptor.forClass(Request.class);
        Mockito.verify(configuration.getOkHttpClient()).newCall(captor.capture());
        Request request = captor.getValue();
        Assertions.assertEquals("POST", request.method());
        Assertions.assertEquals("http://homeassistant:8123/api/services/tts/speak", request.url().toString());
        Buffer buffer = new Buffer();
        Assertions.assertNotNull(request.body());
        request.body().writeTo(buffer);
        JsonNode json = mapper.readTree(buffer.readUtf8());
        Assertions.assertEquals(3, json.size());
        Assertions.assertEquals("tts.piper", json.get("entity_id").asText());
        Assertions.assertEquals("media_player.kitchen", json.get("media_player_entity_id").asText());
        Assertions.assertEquals(message, json.get("message").asText());
    }

    @Test
    void sendsProviderOptionsWithVoice() throws IOException {
        Configuration configuration = Mockito.mock(Configuration.class, Mockito.RETURNS_DEEP_STUBS);
        ObjectMapper mapper = new ObjectMapper();
        Mockito.when(configuration.getObjectMapper()).thenReturn(mapper);
        Mockito.when(configuration.getBaseUrl()).thenReturn(URI.create("http://homeassistant:8123/api").toURL());
        Call call = Mockito.mock(Call.class);
        Response response = Mockito.mock(Response.class);
        Mockito.when(response.isSuccessful()).thenReturn(true);
        Mockito.when(call.execute()).thenReturn(response);
        Mockito.when(configuration.getOkHttpClient().newCall(Mockito.any(Request.class))).thenReturn(call);

        new TextToSpeechServiceImpl(configuration).speak("tts.piper", "media_player.kitchen", "Hello",
                Map.of("voice", "en_US-lessac-medium", "preferred_sample_rate", 44100));

        ArgumentCaptor<Request> captor = ArgumentCaptor.forClass(Request.class);
        Mockito.verify(configuration.getOkHttpClient()).newCall(captor.capture());
        Buffer buffer = new Buffer();
        captor.getValue().body().writeTo(buffer);
        JsonNode json = mapper.readTree(buffer.readUtf8());
        Assertions.assertEquals(mapper.readTree("""
                {"entity_id":"tts.piper","media_player_entity_id":"media_player.kitchen","message":"Hello",
                 "options":{"voice":"en_US-lessac-medium","preferred_sample_rate":44100}}
                """), json);
    }

    @Test
    void sendsSelectedVoiceWithConvenienceOverload() throws IOException {
        ServiceService service = Mockito.mock(ServiceService.class);
        TextToSpeechService textToSpeechService = new TextToSpeechServiceImpl(service);

        textToSpeechService.speak("tts.piper", "en_US-lessac-medium", "media_player.kitchen", "Hello!");

        ArgumentCaptor<Object> data = ArgumentCaptor.forClass(Object.class);
        Mockito.verify(service).callService(Mockito.eq("tts"), Mockito.eq("speak"), data.capture());
        ObjectMapper mapper = new ObjectMapper();
        Assertions.assertEquals(mapper.readTree("""
                {"entity_id":"tts.piper","media_player_entity_id":"media_player.kitchen","message":"Hello!",
                 "options":{"voice":"en_US-lessac-medium"}}
                """), mapper.valueToTree(data.getValue()));
    }

    @Test
    void rejectsBlankVoiceWithoutCallingHomeAssistant() {
        ServiceService service = Mockito.mock(ServiceService.class);
        TextToSpeechService textToSpeechService = new TextToSpeechServiceImpl(service);

        for (String voice : new String[] {null, "", " \n\t"}) {
            Assertions.assertThrows(IllegalArgumentException.class,
                    () -> textToSpeechService.speak("tts.piper", voice, "media_player.kitchen", "Hello"));
        }
        Mockito.verifyNoInteractions(service);
    }

    @Test
    void rejectsNullOptionsWithoutCallingHomeAssistant() {
        ServiceService service = Mockito.mock(ServiceService.class);
        TextToSpeechService textToSpeechService = new TextToSpeechServiceImpl(service);

        Assertions.assertThrows(NullPointerException.class,
                () -> textToSpeechService.speak("tts.piper", "media_player.kitchen", "Hello", (Map<String, ?>) null));
        Mockito.verifyNoInteractions(service);
    }

    @Test
    void rejectsInvalidArgumentsWithoutCallingHomeAssistant() {
        ServiceService service = Mockito.mock(ServiceService.class);
        TextToSpeechService textToSpeechService = new TextToSpeechServiceImpl(service);

        for (String id : new String[] {null, "", " ", "piper", "tts.", "media_player.piper", "tts.bad id"}) {
            Assertions.assertThrows(IllegalArgumentException.class,
                    () -> textToSpeechService.speak(id, "media_player.kitchen", "Hello"));
        }
        for (String id : new String[] {null, "", " ", "kitchen", "media_player.", "tts.kitchen"}) {
            Assertions.assertThrows(IllegalArgumentException.class,
                    () -> textToSpeechService.speak("tts.piper", id, "Hello"));
        }
        for (String message : new String[] {null, "", " \n\t"}) {
            Assertions.assertThrows(IllegalArgumentException.class,
                    () -> textToSpeechService.speak("tts.piper", "media_player.kitchen", message));
        }
        Assertions.assertThrows(IllegalArgumentException.class,
                () -> textToSpeechService.speak("tts.piper", "media_player.kitchen", " ", Map.of("voice", "voice")));
        Mockito.verifyNoInteractions(service);
    }

    @Test
    void propagatesTransportFailure() throws IOException {
        Configuration configuration = Mockito.mock(Configuration.class, Mockito.RETURNS_DEEP_STUBS);
        Mockito.when(configuration.getObjectMapper()).thenReturn(new ObjectMapper());
        Mockito.when(configuration.getBaseUrl()).thenReturn(URI.create("http://homeassistant:8123/api").toURL());
        Call call = Mockito.mock(Call.class);
        Mockito.when(call.execute()).thenThrow(new IOException("Connection failed"));
        Mockito.when(configuration.getOkHttpClient().newCall(Mockito.any(Request.class))).thenReturn(call);

        Assertions.assertThrows(ClientException.class,
                () -> new TextToSpeechServiceImpl(configuration).speak("tts.piper", "media_player.kitchen", "Hello"));
    }

    @Test
    void propagatesSerializationFailure() throws JsonProcessingException {
        Configuration configuration = Mockito.mock(Configuration.class);
        ObjectMapper mapper = Mockito.mock(ObjectMapper.class);
        Mockito.when(configuration.getObjectMapper()).thenReturn(mapper);
        Mockito.when(mapper.writeValueAsString(Mockito.any()))
                .thenThrow(new JsonProcessingException("Serialization failed") {});

        Assertions.assertThrows(ClientException.class,
                () -> new TextToSpeechServiceImpl(configuration).speak("tts.piper", "media_player.kitchen", "Hello"));
    }
}
