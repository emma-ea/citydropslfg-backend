/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.oddlycodes.config;

import jakarta.enterprise.context.RequestScoped;
import lombok.Getter;
import lombok.Setter;

/**
 *
 * @author root
 */
@RequestScoped
@Getter
@Setter
public class AuthenticatedPlayer {

    private String id;
    private String username;
    private String handle;

    public boolean isAuthenticated() {
        return id != null;
    }

}
