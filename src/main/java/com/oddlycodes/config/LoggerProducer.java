/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.oddlycodes.config;

import jakarta.enterprise.inject.Produces;
import jakarta.enterprise.inject.spi.InjectionPoint;
import java.util.logging.Logger;

/**
 *
 * @author root
 */
public class LoggerProducer {
    
    @Produces
    private Logger setupLogger(InjectionPoint ip) {
        return Logger.getLogger(ip.getMember().getDeclaringClass().getSimpleName());
    }
    
}
