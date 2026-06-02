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
public record EpicUserInfo(
        String sub,
        @JsonbProperty("account_id") String accountId,
        @JsonbProperty("display_name") String displayName,
        @JsonbProperty("preferred_language") String preferredLanguage,
        String email,
        String country) {

}
