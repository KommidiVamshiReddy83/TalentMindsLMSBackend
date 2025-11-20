package com.hypergrid.lms.security;

import com.hypergrid.lms.entity.User;
import com.hypergrid.lms.service.UserService;
import io.jsonwebtoken.ExpiredJwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtTokenUtil jwtTokenUtil;
    private final UserService userService;
    private final Logger log= LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    public JwtAuthenticationFilter(JwtTokenUtil jwtTokenUtil, UserService userService) {
        this.jwtTokenUtil = jwtTokenUtil;
        this.userService = userService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws  ServletException, IOException {
//        Authorization header is standard. The format we expect is:
//        Authorization: Bearer <jwt-token>
        String authHeader = request.getHeader("Authorization");
        String token = null;
        String email = null;

        // Extract Bearer token
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            token = authHeader.substring(7);
        }

        // Extract email
        if (token != null) {
            try {
                email = jwtTokenUtil.extractEmail(token);
            } catch (ExpiredJwtException e) {
                log.warn("JWT Token expired for request :{} ",request.getRequestURI());
//                request.getRequestURI() returns which API endpoint the client is trying to access.
            } catch (Exception e) {
                log.warn("Invalid JWT Token for request :{} ",request.getRequestURI());
            }
        }

        // If we got email and context not already authenticated
        if (email != null && SecurityContextHolder.getContext().getAuthentication() == null) {

            User user = userService.findByEmail(email).orElse(null);

            if (user != null && jwtTokenUtil.validateToken(token, user.getEmail())) {

                // Convert role to authority
                String role = user.getRole().name(); // e.g. ADMIN
                SimpleGrantedAuthority authority =
                        new SimpleGrantedAuthority("ROLE_" + role);

                // Create authentication token
                UsernamePasswordAuthenticationToken authToken =
                        new UsernamePasswordAuthenticationToken(
                                user,
                                null,
                                List.of(authority)
                        );

                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                // Set authentication
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        }

        filterChain.doFilter(request, response);
    }


}
