/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.oddlycodes.rest;

import com.oddlycodes.config.AuthenticatedPlayer;
import com.oddlycodes.config.Secured;
import com.oddlycodes.entity.Player;
import com.oddlycodes.exception.AppException;
import com.oddlycodes.model.ApiResponse;
import com.oddlycodes.model.AuthInitiateRequest;
import com.oddlycodes.model.AuthInitiateResponse;
import com.oddlycodes.model.PinRequest;
import com.oddlycodes.model.PlayerInfoResponse;
import com.oddlycodes.service.AuthService;
import com.oddlycodes.service.AuthSessionRegistry;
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
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import org.eclipse.microprofile.config.inject.ConfigProperty;

/**
 *
 * @author root
 */
@Path("/v1/auth")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AuthResource {

    @Inject
    private AuthService authService;

    @Inject
    private AuthSessionRegistry registry;

    @Inject
    @ConfigProperty(name = "epic.client-id")
    private String epicClientId;

    @Inject
    @ConfigProperty(name = "epic.redirect-uri")
    private String epicRedirectUri;

    @Inject
    @ConfigProperty(name = "epic.scope")
    private String epicScope;

    @Inject
    @ConfigProperty(name = "epic.authorize-url")
    private String epicAuthorizeUrl;
    
    @Inject
    private AuthenticatedPlayer authPlayer;

    @POST
    @Path("/initiate")
    public Response initiateAuth(@Valid AuthInitiateRequest request) {

        String sessionId = UUID.randomUUID().toString();

        switch (request.provider()) {
            case "epic" -> {
                registry.register(sessionId, request.serial());

                var api = new ApiResponse();
                api.setMessage("Login auth initiated");
                api.setCode("00");
                api.setData(new AuthInitiateResponse(generateEpicUrl(sessionId), sessionId));
                api.setStatus("AUTH_INITIATED");

                return Response.ok().entity(api).build();
            }
            default -> {
                var api = new ApiResponse();
                api.setCode("01");
                api.setMessage("Auth provider not recognised");
                api.setStatus("AUTH_INITIATION_FAILED");
                return Response.status(400).entity(api).build();
            }
        }

    }
    
    @GET
    @Path("/me")
    @Secured
    public Response userProfile() {
        Player player = authService.retrievePlayer(authPlayer.getId());
        PlayerInfoResponse playerRes = PlayerInfoResponse.from(player);
        var api = new ApiResponse();
        api.setCode("00");
        api.setMessage("Player profile retrieved");
        api.setStatus("AUTH_PLAYER_PROFILE");
        api.setData(playerRes);
        return Response.ok().entity(api).build();
    }

    private String generateEpicUrl(String state) {
        return epicAuthorizeUrl
                + "?client_id=" + enc(epicClientId)
                + "&response_type=code"
                + "&redirect_uri=" + enc(epicRedirectUri)
                + "&scope=" + enc(epicScope)
                + "&state=" + enc(state);
    }
    
    @POST
    @Path("/setup-pin")
    @Produces(MediaType.APPLICATION_JSON)
    @Secured
    public Response setupPlayerPin(@Valid PinRequest request) {
        
        var player = authService.setupPlayerPin(authPlayer.getId(), request.pin());
        
        var apiResponse = new ApiResponse();
        
        if (player == null) {
            apiResponse.setCode("01");
            apiResponse.setStatus("AUTH_PIN_SETUP_FAILED");
            apiResponse.setMessage("PIN setup failed");
            return Response.status(400).entity(apiResponse).build();
        }
        
        apiResponse.setCode("00");
        apiResponse.setStatus("AUTH_PIN_SETUP");
        apiResponse.setMessage("PIN setup completed");
        return Response.ok().entity(apiResponse).build();
    }
    
    @POST
    @Path("/verify-pin")
    @Produces(MediaType.APPLICATION_JSON)
    @Secured
    public Response verifyPlayerPin(@Valid PinRequest request) {
        
        var player = authService.verifyPlayerPin(authPlayer.getId(), request.pin());
        
        var apiResponse = new ApiResponse();
        
        if (player == null) {
            apiResponse.setCode("01");
            apiResponse.setStatus("AUTH_PIN_SETUP_FAILED");
            apiResponse.setMessage("PIN setup failed");
            return Response.status(400).entity(apiResponse).build();
        }
        
        apiResponse.setCode("00");
        apiResponse.setStatus("AUTH_PIN_SETUP");
        apiResponse.setMessage("PIN setup completed");
        return Response.ok().entity(apiResponse).build();
    }

    @GET
    @Path("/callback/epic")
    @Produces(MediaType.TEXT_HTML)
    public Response handleEpicCallback(@QueryParam("code") String code,
                                       @QueryParam("state") String state,
                                       @QueryParam("error") String error,
                                       @QueryParam("error_description") String errorDescription) {

        if (error != null) {
            return htmlPage(Response.Status.OK,
                    "Sign-in cancelled",
                    errorDescription != null ? errorDescription : error);
        }
        if (code == null || state == null) {
            return htmlPage(Response.Status.BAD_REQUEST,
                    "Missing parameters",
                    "Expected code and state on the callback URL.");
        }

        try {
            authService.completeEpicAuth(state, code);
            return htmlPage(Response.Status.OK,
                    "Sign-in complete",
                    "You can close this tab and return to the app.");
        } catch (AppException ex) {
            return htmlPage(Response.Status.BAD_REQUEST,
                    "Sign-in failed",
                    ex.getMessage());
        }
    }
    
    
    @GET
    @Path("/logout")
    @Produces(MediaType.APPLICATION_JSON)
    @Secured
    public Response logoutUser() {
        // TODO: unsubscribe from fcm
        var api = new ApiResponse();
        api.setCode("00");
        api.setMessage("Logout completed");
        api.setStatus("AUTH_LOGOUT");
        return Response.ok().entity(api).build();
    }

    private static String enc(String s) {
        return URLEncoder.encode(s, StandardCharsets.UTF_8);
    }

    private static Response htmlPage(Response.Status status, String title, String body) {
        String html = "<!doctype html><html><head><meta charset=\"utf-8\"><title>"
                + escape(title) + "</title></head>"
                + "<body style=\"font-family:system-ui;padding:2rem;max-width:32rem;margin:auto\">"
                + "<h1>" + escape(title) + "</h1><p>" + escape(body) + "</p>"
                + "</body></html>";
        return Response.status(status).type(MediaType.TEXT_HTML).entity(html).build();
    }

    private static String escape(String s) {
        return s == null ? "" : s
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }

}
