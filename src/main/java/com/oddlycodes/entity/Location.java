/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.oddlycodes.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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
@Table(name = "PLAYER_LOCATION")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class Location extends AbstractEntity {

    @Column(name = "LATITUDE")
    private double latitude;
    
    @Column(name = "LONGITUDE")
    private double longitude;
    
    @Column(name = "CITY")
    private String city;
    
    @Column(name = "COUNTRY_ISO")
    private String countryIso;
    
    @Column(name = "RANGE_RADIUS")
    private int radius;
    
}
