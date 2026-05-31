/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.oddlycodes.model;

import com.oddlycodes.entity.enums.PlayFormat;
import com.oddlycodes.entity.enums.PlayLevel;
import java.time.LocalDateTime;

/**
 *
 * @author root
 */
public record CityDropRequest(String title, String description, LocalDateTime dateTime, PlayFormat format, PlayLevel level) {
    
}
