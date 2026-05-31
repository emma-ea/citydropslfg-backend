/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.oddlycodes.rest;

import com.oddlycodes.config.AuthenticatedPlayer;
import com.oddlycodes.config.Secured;
import com.oddlycodes.entity.Location;
import com.oddlycodes.model.ApiResponse;
import com.oddlycodes.model.LocationRequest;
import com.oddlycodes.service.LocationService;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/**
 *
 * @author root
 */
@Path("/v1/location")
public class LocationResource {
    
    @Inject
    private LocationService localService;

    @Inject
    private AuthenticatedPlayer player;
    
    @GET
    @Path("/count")
    @Produces(value = "application/json")
    public Response getLocationPlayersCount(@QueryParam(value = "city") String location) {
        
        int count = localService.playersInLocatioin(location);
        
        var apiResponse = new ApiResponse();
        apiResponse.setCode("00");
        apiResponse.setStatus("PLAYER_COUNT");
        apiResponse.setData(count);
        apiResponse.setMessage("Retrieved players in location");
        
        return Response.ok().entity(apiResponse).build();
    }
    
    @POST
    @Secured
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response savePlayerLocation(@Valid LocationRequest request) {

        Location ret = localService.saveLocation(request, player.getId());

        var apiResponse = new ApiResponse();
        apiResponse.setCode("00");
        apiResponse.setStatus("PLAYER_LOCATION_SAVED");
        apiResponse.setData(ret);
        apiResponse.setMessage("Player location saved");

        return Response.ok().entity(apiResponse).build();

    }
    
    
}
