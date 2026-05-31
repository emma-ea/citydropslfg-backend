/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.oddlycodes.rest.handler;

import com.oddlycodes.config.AuthenticatedPlayer;
import com.oddlycodes.config.JwtProvider;
import com.oddlycodes.config.Secured;
import com.oddlycodes.exception.AppException;
import com.oddlycodes.model.ApiResponse;
import io.jsonwebtoken.Claims;
import jakarta.inject.Inject;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.Provider;
import java.io.IOException;

/**
 *
 * @author root
 */
@Provider
@Secured
public class SecurityTokenHandler implements ContainerRequestFilter {

    private static final String BEARER_PREFIX = "Bearer ";

    @Inject
    private JwtProvider jwtProvider;

    @Inject
    private AuthenticatedPlayer authenticatedPlayer;

    @Override
    public void filter(ContainerRequestContext requestContext) throws IOException {

        String header = requestContext.getHeaderString(HttpHeaders.AUTHORIZATION);
        if (header == null || !header.startsWith(BEARER_PREFIX)) {
            abort(requestContext, "Missing or malformed Authorization header");
            return;
        }

        String token = header.substring(BEARER_PREFIX.length()).trim();

        try {
            Claims claims = jwtProvider.verify(token);
            authenticatedPlayer.setId(claims.getSubject());
            authenticatedPlayer.setUsername(claims.get("username", String.class));
            authenticatedPlayer.setHandle(claims.get("handle", String.class));
        } catch (AppException ex) {
            abort(requestContext, ex.getMessage());
        }
    }

    private void abort(ContainerRequestContext ctx, String message) {
        var body = new ApiResponse();
        body.setCode("401");
        body.setStatus("UNAUTHORIZED");
        body.setMessage(message);
        ctx.abortWith(Response.status(Response.Status.UNAUTHORIZED)
                .type(MediaType.APPLICATION_JSON)
                .entity(body)
                .build());
    }

}
