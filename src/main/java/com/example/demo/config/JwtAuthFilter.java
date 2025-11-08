package com.example.demo.config;

import com.example.demo.service.CustomUserDetailsService;
import com.example.demo.service.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.io.IOException;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {
    private static final Logger logger = LoggerFactory.getLogger(JwtAuthFilter.class);

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private CustomUserDetailsService userDetailsService;

    @Override
    protected boolean shouldNotFilter(@SuppressWarnings("null") HttpServletRequest request) {
        String path = request.getRequestURI();
        logger.info("Checking if should filter path: {}", path);
        return path.startsWith("/api/auth/");
    }

    @Override
    protected void doFilterInternal(@SuppressWarnings("null") HttpServletRequest request,
                                  @SuppressWarnings("null")   HttpServletResponse response,
                                  @SuppressWarnings("null")   FilterChain filterChain) throws ServletException, IOException {
        try {
            logger.info("Processing request: {}", request.getRequestURI());
            
            final String authHeader = request.getHeader("Authorization");
            logger.info("Authorization header: {}", authHeader);
            
            String username = null;
            String jwtToken = null;

            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                jwtToken = authHeader.substring(7);
                try {
                    username = jwtUtil.extractUsername(jwtToken);
                    logger.info("Extracted username from token: {}", username);
                } catch (Exception e) {
                    logger.error("Error extracting username from token: {}", e.getMessage());
                }
            } else {
                logger.warn("No Bearer token found in Authorization header");
            }

            if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                try {
                    UserDetails userDetails = userDetailsService.loadUserByUsername(username);
                    logger.info("Loaded user details for username: {}, authorities: {}", 
                              username, userDetails.getAuthorities());

                    if (jwtUtil.validateToken(jwtToken, userDetails.getUsername())) {
                        UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                                userDetails, null, userDetails.getAuthorities()
                        );
                        authToken.setDetails(
                                new WebAuthenticationDetailsSource().buildDetails(request)
                        );
                        SecurityContextHolder.getContext().setAuthentication(authToken);
                        logger.info("Authentication set for user: {} with authorities: {}", 
                                  username, userDetails.getAuthorities());
                    } else {
                        logger.warn("Token validation failed for user: {}", username);
                    }
                } catch (Exception e) {
                    logger.error("Error processing user details: {}", e.getMessage());
                }
            } else {
                logger.warn("Username is null or authentication already exists");
            }
        } catch (Exception e) {
            logger.error("Error processing JWT token: {}", e.getMessage(), e);
        }

        filterChain.doFilter(request, response);
    }
}
