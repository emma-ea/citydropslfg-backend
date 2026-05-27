/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.oddlycodes.entity;

import com.oddlycodes.entity.enums.ActionStatus;
import com.oddlycodes.entity.enums.PlayFormat;
import com.oddlycodes.entity.enums.PlayLevel;
import com.oddlycodes.entity.enums.PlayStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 *
 * @author root
 */
@Entity
@Table(name = "CITY_DROP")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class CityDrop extends AbstractEntity {
    
    @Column(name = "TITLE", nullable = false)
    private String title;
    
    @Column(name = "DESCRIPTION")
    private String description;
    
    @Column(name = "DATE_TIME")
    private LocalDateTime dateTime;
    
    @JoinColumn(name = "CELL_LEADER")
    @ManyToOne
    private Player cellLeader;
    
    @ManyToMany
    @JoinTable(
        name = "CITY_DROP_RECRUITS",
        joinColumns = @JoinColumn(name = "CITY_DROP_ID"),
        inverseJoinColumns = @JoinColumn(name = "PLAYER_ID")
    )
    private Set<Player> recruits = new HashSet<>();
    
    @Column(name = "STATUS")
    @Enumerated(EnumType.STRING)
    private PlayStatus actionStatus;
    
    @Column(name = "PLAY_FORMAT")
    @Enumerated(EnumType.STRING)
    private PlayFormat playFormat; // play format will determine, how many recruits
    
    @Column(name = "PLAY_LEVEL")
    @Enumerated(EnumType.STRING)
    private PlayLevel playLevel;
    
}
