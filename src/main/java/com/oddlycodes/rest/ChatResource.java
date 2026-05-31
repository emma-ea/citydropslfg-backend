/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.oddlycodes.rest;

import com.oddlycodes.config.AuthenticatedPlayer;
import com.oddlycodes.config.Secured;
import com.oddlycodes.entity.CityDropChat;
import com.oddlycodes.model.ApiResponse;
import com.oddlycodes.model.ChatRequest;
import com.oddlycodes.service.ChatService;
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
import java.util.List;

/**
 *
 * @author root
 */
@Path("/v1/chat")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON) 
public class ChatResource {

    @Inject
    private ChatService chatService;

    @Inject
    private AuthenticatedPlayer player;

    @POST
    @Secured
    public Response postChat(@Valid ChatRequest request) {
        CityDropChat chat = chatService.postChat(request, player.getId());

        var apiResponse = new ApiResponse();
        apiResponse.setCode("00");
        apiResponse.setStatus("CHAT_POSTED");
        apiResponse.setData(chat);
        apiResponse.setMessage("Comment posted");

        return Response.status(Response.Status.CREATED).entity(apiResponse).build();
    }

    @GET
    public Response listChats(@QueryParam("dropId") String dropId) {
        List<CityDropChat> chats = chatService.fetchChats(dropId);

        var apiResponse = new ApiResponse();
        apiResponse.setCode("00");
        apiResponse.setStatus("CHATS");
        apiResponse.setData(chats);
        apiResponse.setMessage("Retrieved chats");

        return Response.ok().entity(apiResponse).build();
    }

}
