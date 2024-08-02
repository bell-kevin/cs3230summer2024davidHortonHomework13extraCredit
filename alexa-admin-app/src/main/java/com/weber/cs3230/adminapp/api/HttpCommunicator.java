package com.weber.cs3230.adminapp.api;

import com.google.gson.Gson;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public class HttpCommunicator {

    public <T> T communicate(String method, String urlString, Class<T> responseClass) {
        return communicate(method, urlString, null, responseClass);
    }

    public <T> T communicate(String method, String urlString, String payload, Class<T> responseClass) {
        HttpURLConnection urlConnection = null;
        try {
            final boolean hasPayload = payload != null && payload.trim().length() > 0;
            final URL url = new URL(urlString);
            urlConnection = (HttpURLConnection) url.openConnection();
            urlConnection.setRequestMethod(method);

            // Set this to true only if there is a payload and method is not DELETE
            if (hasPayload && !method.equals("DELETE")) {
                urlConnection.setDoOutput(true);
            } else {
                urlConnection.setDoOutput(false);
            }

            urlConnection.setDoInput(true);
            urlConnection.setReadTimeout(20_000); // 20 seconds timeout
            urlConnection.setConnectTimeout(20_000);
            urlConnection.setRequestProperty("Content-Type", "application/json");

            if (hasPayload && !method.equals("DELETE")) {
                try (OutputStreamWriter writer = new OutputStreamWriter(urlConnection.getOutputStream(), StandardCharsets.UTF_8)) {
                    writer.write(payload);
                }
            }

            final int statusCode = urlConnection.getResponseCode();
            final boolean goodResponseCode = statusCode < HttpURLConnection.HTTP_BAD_REQUEST;
            final InputStream inputStream = goodResponseCode ? urlConnection.getInputStream() : urlConnection.getErrorStream();

            final String response = inputStreamToString(inputStream);
            if (!goodResponseCode) {
                throw new RuntimeException("Communication to " + urlString + " failed with status code " + statusCode + " and response " + response);
            }

            try {
                return new Gson().fromJson(response, responseClass);
            } catch (Exception e) {
                if (responseClass == String.class) { // Adjust this check as needed
                    System.out.println("Failed to parse response into JSON, returning raw response instead...");
                    return responseClass.cast(response);
                }
                throw e;
            }
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to run communication for " + urlString + " " + method, e);
        } finally {
            if (urlConnection != null) {
                urlConnection.disconnect();
            }
        }
    }

    private String inputStreamToString(final InputStream inputStream) throws IOException {
        final StringBuilder sb = new StringBuilder();
        try (InputStreamReader reader = new InputStreamReader(inputStream, StandardCharsets.UTF_8);
             BufferedReader rd = new BufferedReader(reader)) {
            String line;
            while ((line = rd.readLine()) != null) {
                sb.append(line);
            }
        }
        return sb.toString();
    }
}
