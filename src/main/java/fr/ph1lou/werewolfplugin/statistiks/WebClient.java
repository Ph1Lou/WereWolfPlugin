package fr.ph1lou.werewolfplugin.statistiks;

import org.jetbrains.annotations.Nullable;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

/**
 * Requêtes HTTPS simples, à lancer hors du thread principal.
 */
final class WebClient {

    private static final int CONNECT_TIMEOUT_MS = 5000;
    private static final int READ_TIMEOUT_MS = 30000;
    private static final int MAX_RESPONSE_BYTES = 256 * 1024;

    private WebClient() {
    }

    static String get(String address) throws IOException {
        Response response = send(address, null);
        if (response.status != HttpURLConnection.HTTP_OK) {
            throw new IOException(address + " answered " + response.status);
        }
        return response.body;
    }

    static Response post(String address, String json) throws IOException {
        return send(address, json);
    }

    private static Response send(String address, @Nullable String json) throws IOException {
        if (!address.startsWith("https://")) {
            throw new IOException("Address without https refused");
        }
        HttpURLConnection connection = (HttpURLConnection) new URL(address).openConnection();
        try {
            connection.setConnectTimeout(CONNECT_TIMEOUT_MS);
            connection.setReadTimeout(READ_TIMEOUT_MS);
            connection.setRequestProperty("Accept", "application/json");
            connection.setRequestProperty("User-Agent", "WereWolfPlugin");
            if (json != null) {
                byte[] content = json.getBytes(StandardCharsets.UTF_8);
                connection.setRequestMethod("POST");
                connection.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
                connection.setDoOutput(true);
                connection.setFixedLengthStreamingMode(content.length);
                try (OutputStream output = connection.getOutputStream()) {
                    output.write(content);
                }
            }
            int status = connection.getResponseCode();
            try (InputStream input = status < 400 ? connection.getInputStream() : connection.getErrorStream()) {
                return new Response(status, read(input));
            }
        } finally {
            connection.disconnect();
        }
    }

    private static String read(@Nullable InputStream input) throws IOException {
        if (input == null) {
            return "";
        }
        ByteArrayOutputStream result = new ByteArrayOutputStream();
        byte[] buffer = new byte[4096];
        int length;
        while ((length = input.read(buffer)) > 0) {
            result.write(buffer, 0, length);
            if (result.size() > MAX_RESPONSE_BYTES) {
                throw new IOException("Response too large");
            }
        }
        return new String(result.toByteArray(), StandardCharsets.UTF_8);
    }

    static final class Response {
        final int status;
        final String body;

        Response(int status, String body) {
            this.status = status;
            this.body = body;
        }
    }
}
