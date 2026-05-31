/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.oddlycodes.rest;

import com.oddlycodes.config.AuthenticatedPlayer;
import com.oddlycodes.config.Secured;
import com.oddlycodes.entity.CityDrop;
import com.oddlycodes.model.ApiResponse;
import com.oddlycodes.model.CityDropRequest;
import com.oddlycodes.model.JoinDropRequest;
import com.oddlycodes.service.CityDropService;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;

/**
 *
 * @author root
 */
@Path("/v1/city-drop")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CityDropResource {

    @Inject
    private CityDropService cdService;

    @Inject
    private AuthenticatedPlayer player;
    
    @POST
    @Path("/join")
    public Response joinDrop(@Valid JoinDropRequest request) {
        CityDrop cd = cdService.joinDrop(request, player.getId());
        if (cd != null) {
            var apiResponse = new ApiResponse();
            apiResponse.setCode("00");
            apiResponse.setStatus("JOINED_DROPS");
            apiResponse.setMessage("Successfully added as recruit");
            return Response.ok().entity(apiResponse).build();
        } else {
            var apiResponse = new ApiResponse();
            apiResponse.setCode("01");
            apiResponse.setStatus("JOINED_DROPS_ERROR");
            apiResponse.setMessage("Failed to be added as recruit. Try again");
            return Response.status(500).entity(this).build();
        }
    }

    @GET
    public Response discoverDrops() {
        List<CityDrop> drops = cdService.fetchDrops();

        var apiResponse = new ApiResponse();
        apiResponse.setCode("00");
        apiResponse.setStatus("CITY_DROPS");
        apiResponse.setData(drops);
        apiResponse.setMessage("Retrieved city drops");

        return Response.ok().entity(apiResponse).build();
    }

    @GET
    @Path("/{id}")
    public Response getDrop(@PathParam("id") String id) {
        CityDrop drop = cdService.findDrop(id);

        var apiResponse = new ApiResponse();
        apiResponse.setCode("00");
        apiResponse.setStatus("CITY_DROP");
        apiResponse.setData(drop);
        apiResponse.setMessage("Retrieved city drop");

        return Response.ok().entity(apiResponse).build();
    }

    @POST
    @Secured
    public Response createDrop(@Valid CityDropRequest request) {
        CityDrop drop = cdService.saveDrop(request, player.getId());

        var apiResponse = new ApiResponse();
        apiResponse.setCode("00");
        apiResponse.setStatus("CITY_DROP_CREATED");
        apiResponse.setData(drop);
        apiResponse.setMessage("Created city drop");

        return Response.status(Response.Status.CREATED).entity(apiResponse).build();
    }

    @PUT
    @Path("/{id}")
    @Secured
    public Response updateDrop(@PathParam("id") String id, @Valid CityDropRequest request) {
        CityDrop drop = cdService.updateDrop(id, request, player.getId());

        var apiResponse = new ApiResponse();
        apiResponse.setCode("00");
        apiResponse.setStatus("CITY_DROP_UPDATED");
        apiResponse.setData(drop);
        apiResponse.setMessage("Updated city drop");

        return Response.ok().entity(apiResponse).build();
    }

    @DELETE
    @Path("/{id}")
    @Secured
    public Response deleteDrop(@PathParam("id") String id) {
        cdService.deleteDrop(id, player.getId());

        var apiResponse = new ApiResponse();
        apiResponse.setCode("00");
        apiResponse.setStatus("CITY_DROP_DELETED");
        apiResponse.setMessage("Deleted city drop");

        return Response.ok().entity(apiResponse).build();
    }

}
