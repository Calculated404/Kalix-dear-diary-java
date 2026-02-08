package com.kalix.diary.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;
import java.util.UUID;

@Slf4j
@Component
public class ServiceTokenFilter extends OncePerRequestFilter {

    private final String serviceToken;

    public ServiceTokenFilter(@Value("${app.service-token}") String serviceToken) {
        this.serviceToken = serviceToken;
    }

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {
        
        String tokenHeader = request.getHeader("X-Service-Token");
        
        if (tokenHeader == null || !tokenHeader.equals(serviceToken)) {
            filterChain.doFilter(request, response);
            return;
        }

        // Service token is valid
        String userIdHeader = request.getHeader("X-User-Id");
        
        if (userIdHeader != null) {
            try {
                UUID userId = UUID.fromString(userIdHeader);
                AuthContext authContext = AuthContext.serviceToken(userId);
                
                UsernamePasswordAuthenticationToken authentication = 
                    new UsernamePasswordAuthenticationToken(
                        authContext,
                        null,
                        Collections.emptyList()
                    );
                
                SecurityContextHolder.getContext().setAuthentication(authentication);
                log.debug("Service token authenticated for user: {}", userId);
            } catch (IllegalArgumentException e) {
                log.warn("Invalid X-User-Id header: {}", userIdHeader);
            }
        } else {
            // Service token without user ID - mark as service token validated
            // This is for endpoints like /telegram/upsert where user doesn't exist yet
            request.setAttribute("serviceTokenValidated", true);
            log.debug("Service token validated (no user ID)");
        }

        filterChain.doFilter(request, response);
    }
}
