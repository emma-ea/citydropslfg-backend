/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.oddlycodes.entity;

import com.oddlycodes.entity.enums.ActionStatus;
import com.oddlycodes.entity.enums.PlayerStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 *
 * @author root
 */
@Entity
@Table(name = "PLAYER")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class Player extends AbstractEntity {
     
    @Column(name = "HANDLE", nullable = false, unique = true)
    private String playerHandle;
    
    @Column(name = "USERNAME", unique = true, nullable = false)
    private String username;
    
    @Column(name = "EMAIL", unique = true)
    private String email;

    @Column(name = "EPIC_ACCOUNT_ID", unique = true)
    private String epicAccountId;
    
    @JoinColumn(name = "LOCATION")
    @ManyToOne
    private Location location;
    
    @Column(name = "LAST_LOGIN_DATE")
    private LocalDateTime lastLoginDate;
    
    @Column(name = "EMAIL_VERIFIED")
    private Boolean emailVerified;
    
    @Column(name = "STATUS")
    @Enumerated(EnumType.STRING)
    private PlayerStatus status;
    
    @Column(name = "ACTION_STATUS")
    @Enumerated(EnumType.STRING)
    private ActionStatus actionStatus;
    
    @Column(name = "LOGIN_PIN")
    private String loginPin;
    
}
