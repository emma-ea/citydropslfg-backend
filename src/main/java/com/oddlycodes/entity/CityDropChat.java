/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.oddlycodes.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 *
 * @author root
 */
@Entity
@Table(name = "CITY_DROP_CHAT")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class CityDropChat extends AbstractEntity {
    
    @Column(name = "COMMENT")
    private String comment;
    
    @JoinColumn(name = "CITY_DROP")
    @ManyToOne
    private CityDrop cityDrop;
    
}
