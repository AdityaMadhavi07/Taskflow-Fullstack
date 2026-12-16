package com.example.taskflow_backend.security;

import java.io.IOException;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
// OncePerRequestFilter - this ensures that filter will run through each Http
// req only once
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final CustomUserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        // 1. read the auth header of request
        final String authHeader = request.getHeader("Authorization");

        // if no header present/no bearer then search for endpoints
        if (authHeader == null || !authHeader.startsWith("Bearer")) {
            filterChain.doFilter(request, response);
            return;
        }

        // 2. extracting og- JWT token string from bearer
        final String token = authHeader.substring(7);
        final String userEmail = jwtUtil.extractEmail(token);

        // email fetched but user is not authenticated in SecurityContext
        if (userEmail != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            UserDetails userDetails = userDetailsService.loadUserByUsername(userEmail);

            // check the token validity and expiry
            if (jwtUtil.isTokenValid(token, userDetails.getUsername())) {
                // create auth obj for Spring Security
                UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                        userDetails, null, userDetails.getAuthorities());
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                // set the user in SecurityContextHolder, spring will consider this req
                // authenticated now
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        }

        // forward the request to next controller/filter
        filterChain.doFilter(request, response);

    }
}
