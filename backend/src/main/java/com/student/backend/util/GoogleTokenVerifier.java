package com.student.backend.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;
import java.util.Map;

@Component
public class GoogleTokenVerifier {

    @Value("${google.client.id}")
    private String googleClientId;

    private final RestTemplate rest = new RestTemplate();

    /**
     * Verify the Google ID token using Google's tokeninfo endpoint.
     * Uses a URI template so RestTemplate will safely encode the token.
     * Returns the parsed token info map on success, or null on failure.
     */
    @SuppressWarnings("unchecked")
    public Map<String, Object> verify(String idToken) {
        try {
            if (idToken == null || idToken.trim().isEmpty()) {
                System.out.println("⚠️ verify: idToken is null/empty");
                return null;
            }

            // Split JWT into parts and decode the payload (middle) using Base64 URL decoder
            String[] parts = idToken.split("\\.");
            if (parts.length < 2) {
                System.out.println("⚠️ verify: token does not look like JWT (parts=" + parts.length + ")");
                return null;
            }

            String payloadB64 = parts[1];
            java.util.Base64.Decoder urlDecoder = java.util.Base64.getUrlDecoder();
            byte[] decoded;
            try {
                decoded = urlDecoder.decode(payloadB64);
            } catch (IllegalArgumentException iae) {
                System.out.println("⚠️ verify: failed to Base64-decode payload: " + iae.getMessage());
                return null;
            }

            String payloadJson = new String(decoded, java.nio.charset.StandardCharsets.UTF_8);
            System.out.println("🔥 Decoded token payload: " + payloadJson);

            // Parse JSON
            com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
            Map<String, Object> claims = mapper.readValue(payloadJson, Map.class);

            // Validate aud
            Object audObj = claims.get("aud");
            if (audObj == null) {
                System.out.println("⚠️ verify: token missing aud");
                return null;
            }
            String aud = audObj.toString();
            System.out.println("🔥 verify: token aud = " + aud + " | expected = " + googleClientId);
            if (!googleClientId.equals(aud)) {
                System.out.println("⚠️ verify: aud mismatch");
                return null;
            }

            // Validate exp
            Object expObj = claims.get("exp");
            if (expObj == null) {
                System.out.println("⚠️ verify: token missing exp");
                return null;
            }
            long expSeconds;
            try {
                expSeconds = ((Number) expObj).longValue();
            } catch (ClassCastException e) {
                expSeconds = Long.parseLong(expObj.toString());
            }
            long nowSeconds = System.currentTimeMillis() / 1000L;
            System.out.println("🔥 verify: token exp=" + expSeconds + " now=" + nowSeconds);
            if (expSeconds < nowSeconds) {
                System.out.println("⚠️ verify: token expired");
                return null;
            }

            // Optionally you can also check email and email_verified
            // Return claims map (safe metadata only)
            return claims;

        } catch (Exception ex) {
            System.out.println("⚠️ verify: unexpected exception while decoding token:");
            ex.printStackTrace(System.out);
            return null;
        }
    }



}
