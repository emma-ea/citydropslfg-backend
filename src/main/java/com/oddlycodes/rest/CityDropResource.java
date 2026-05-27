/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.oddlycodes.rest;

import com.oddlycodes.service.CityDropService;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.core.Response;

/**
 *
 * @author root
 */
@Path("/v1/city-drop")
public class CityDropResource {
    
    @Inject
    private CityDropService cdService;
    
    @GET
    public Response discoverDrops() {
        
        return Response.ok().build();
        
    }
    
}
