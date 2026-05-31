/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.oddlycodes.model;

import jakarta.json.bind.annotation.JsonbProperty;

/**
 *
 * @author root
 */
public record EpicTokenResponse(
        @JsonbProperty("access_token") String accessToken,
        @JsonbProperty("expires_in") int expiresIn,
        @JsonbProperty("token_type") String tokenType,
        @JsonbProperty("refresh_token") String refreshToken,
        @JsonbProperty("account_id") String accountId) {

}
