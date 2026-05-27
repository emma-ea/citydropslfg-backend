/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.oddlycodes.service;

import com.oddlycodes.entity.Location;
import com.oddlycodes.model.LocationRequest;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 *
 * @author root
 */
@Stateless
public class LocationService {
    
    @Inject
    private DatabaseService dbService;
    
    @Inject
    private Logger logger;
    
    public Location saveLocation(LocationRequest data) {
        
        try {
            
            
            
        } catch (Exception ex) {
            logger.log(Level.SEVERE, ex.getMessage(), ex.fillInStackTrace());
        }
        
        return null;
        
    }
    
    public int playersInLocatioin(String city) {
        return 4;
    }
    
}
