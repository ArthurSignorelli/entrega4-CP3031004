package com.exemplo.secrest.security.authentication;

import com.exemplo.secrest.repository.UserRepository;
import com.exemplo.secrest.security.service.*;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;

@Component
public class UserAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private JwtTokenService jwtTokenService;

    @Autowired
    private UserRepository userRepository;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, 
                                    FilterChain filterChain) throws ServletException, IOException {
        String token = recoveryToken(request);
        
        if (token != null) {
            String subject = jwtTokenService.getSubjectFromToken(token);
            userRepository.findByEmail(subject).ifPresent(user -> {
                UserDetailsImpl userDetails = new UserDetailsImpl(user);
                SecurityContextHolder.getContext().setAuthentication(
                    new UsernamePasswordAuthenticationToken(userDetails, null, 
                        userDetails.getAuthorities()));
            });
        }
        
        filterChain.doFilter(request, response);
    }

    private String recoveryToken(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        return authHeader != null && authHeader.startsWith("Bearer ") 
            ? authHeader.substring(7) : null;
    }
}