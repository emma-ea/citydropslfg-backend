/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.oddlycodes.model;

import com.oddlycodes.entity.Player;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 *
 * @author root
 */
@NoArgsConstructor
@Data
public class PlayerInfoResponse {
    
    private String playerHandle;
    
    private String username;
    
    private String email;

    private String epicAccountId;
    
    private String location;
    
    private Boolean emailVerified;
    
    private String playerStatus;
    
    private String actionStatus;
    
    public static PlayerInfoResponse from(Player player) {
        PlayerInfoResponse res = new PlayerInfoResponse();
        res.setPlayerHandle(player.getPlayerHandle());
        res.setUsername(player.getUsername());
        res.setEmail(player.getEmail());
        res.setEpicAccountId(player.getEpicAccountId());
        res.setPlayerStatus(player.getStatus() != null ? player.getStatus().name() : null);
        res.setActionStatus(player.getActionStatus() != null ? player.getActionStatus().name() : null);
        res.setEmailVerified(player.getEmailVerified());
        return res;
    }
        
}
