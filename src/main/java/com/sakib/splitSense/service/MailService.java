package com.sakib.splitSense.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

@Service
public class MailService {
    private static final Logger log = LoggerFactory.getLogger(MailService.class);
    private final RestClient client = RestClient.create("https://api.brevo.com");

    @Value("${BREVO_API_KEY:}")
    private String apiKey;

    @Value("${MAIL_FROM:}")
    private String from;

    // sent in the background, so the reply takes the same time whether or not the email exists
    public void sendResetCode(String to, String code) {
        CompletableFuture.runAsync(() -> {
            try {
                client.post().uri("/v3/smtp/email")
                        .header("api-key", apiKey)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(Map.of(
                                "sender", Map.of("email", from, "name", "settleBud"),
                                "to", List.of(Map.of("email", to)),
                                "subject", "Your settleBud password code",
                                "textContent", "Your code is " + code + ". It expires in 10 minutes. "
                                        + "If you didn't ask for this, ignore this email."))
                        .retrieve()
                        .toBodilessEntity();
            } catch (Exception e) {
                log.error("Could not send reset email: {}", e.getMessage());
            }
        });
    }
}
