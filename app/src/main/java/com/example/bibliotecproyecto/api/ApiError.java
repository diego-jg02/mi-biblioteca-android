package com.example.bibliotecproyecto.api;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;

import retrofit2.Response;

/** Convierte el JSON {error: "..."} del servidor en un texto apto para la UI. */
public final class ApiError {
    private ApiError() { }

    public static String mensaje(Response<?> response, String fallback) {
        if (response.errorBody() == null) return fallback;
        try {
            JsonObject json = JsonParser.parseString(response.errorBody().string()).getAsJsonObject();
            return json.has("error") ? json.get("error").getAsString() : fallback;
        } catch (IOException | RuntimeException e) {
            return fallback;
        }
    }
}
