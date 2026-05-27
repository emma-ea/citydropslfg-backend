/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.oddlycodes.service;

import com.oddlycodes.entity.CityDrop;
import com.oddlycodes.entity.enums.PlayFormat;
import com.oddlycodes.entity.enums.PlayStatus;
import com.oddlycodes.model.CityDropRequest;
import com.oddlycodes.utils.EntityUtils;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 *
 * @author root
 */
@Stateless
public class CityDropService {
    
    @Inject
    private DatabaseService dbService;
    
    @Inject
    private EntityUtils entityUtils;
    
    @Inject
    private Logger logger;
    
    private List<CityDrop> fetchDrops() {
        return Collections.emptyList();
    }
    
    private CityDrop saveDrop(CityDropRequest data) {
        try {
            CityDrop cd = new CityDrop();
            cd.setTitle(data.title());
            cd.setDescription(data.description());
            cd.setDateTime(data.dateTime());
            cd.setActionStatus(PlayStatus.PENDING);
            cd.setPlayFormat(data.format());
            cd.setPlayLevel(data.level());

            entityUtils.idGenerator(cd, "");
            return cd;
        } catch (Exception ex) {
            logger.log(Level.SEVERE, ex.getMessage(), ex.getStackTrace());
        }
        return null;
    }
    
}
