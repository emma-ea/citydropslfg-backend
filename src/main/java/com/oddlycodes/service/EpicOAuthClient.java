/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.oddlycodes.service;

import com.oddlycodes.exception.AppException;
import com.oddlycodes.model.EpicTokenResponse;
import com.oddlycodes.model.EpicUserInfo;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.json.bind.Jsonb;
import jakarta.json.bind.JsonbBuilder;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Base64;
import java.util.logging.Logger;
import org.eclipse.microprofile.config.inject.ConfigProperty;

/**
 *
 * @author root
 */
@ApplicationScoped
public class EpicOAuthClient {

    @Inject
    @ConfigProperty(name = "epic.client-id")
    private String clientId;

    @Inject
    @ConfigProperty(name = "epic.client-secret")
    private String clientSecret;

    @Inject
    @ConfigProperty(name = "epic.redirect-uri")
    private String redirectUri;

    @Inject
    @ConfigProperty(name = "epic.token-url")
    private String tokenUrl;

    @Inject
    @ConfigProperty(name = "epic.userinfo-url")
    private String userInfoUrl;

    private HttpClient http;
    private Jsonb jsonb;
    
    @Inject
    private Logger logger;

    @PostConstruct
    void init() {
        this.http = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
        this.jsonb = JsonbBuilder.create();
    }

    public EpicTokenResponse exchangeCode(String code) {
        String form = "grant_type=authorization_code"
                + "&code=" + URLEncoder.encode(code, StandardCharsets.UTF_8)
                + "&redirect_uri=" + URLEncoder.encode(redirectUri, StandardCharsets.UTF_8);
        String basic = Base64.getEncoder()
                .encodeToString((clientId + ":" + clientSecret).getBytes(StandardCharsets.UTF_8));

        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(tokenUrl))
                .timeout(Duration.ofSeconds(10))
                .header("Authorization", "Basic " + basic)
                .header("Content-Type", "application/x-www-form-urlencoded")
                .header("Accept", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(form))
                .build();

        HttpResponse<String> res = send(req, "token exchange");
        if (res.statusCode() != 200) {
            throw new AppException("Epic token exchange returned " + res.statusCode() + ": " + res.body());
        }
        logger.fine("exchangeCode >>>>>>>>>>>>>>>>> " + res.body());
        return jsonb.fromJson(res.body(), EpicTokenResponse.class);
    }

    public EpicUserInfo fetchUserInfo(String accessToken) {
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(userInfoUrl))
                .timeout(Duration.ofSeconds(10))
                .header("Authorization", "Bearer " + accessToken)
                .header("Accept", "application/json")
                .GET()
                .build();

        HttpResponse<String> res = send(req, "userinfo lookup");
        if (res.statusCode() != 200) {
            throw new AppException("Epic userinfo returned " + res.statusCode() + ": " + res.body());
        }
        logger.fine("fetchUserInfo >>>>>>>>>>>>>>>>> " + res.body());
        return jsonb.fromJson(res.body(), EpicUserInfo.class);
    }

    private HttpResponse<String> send(HttpRequest req, String label) {
        try {
            return http.send(req, HttpResponse.BodyHandlers.ofString());
        } catch (IOException ex) {
            throw new AppException("Epic " + label + " failed: " + ex.getMessage());
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new AppException("Epic " + label + " interrupted");
        }
    }

}
