package com.example.employee_document_management_system.security;

import com.example.employee_document_management_system.entity.User;
import com.example.employee_document_management_system.repository.UserRepository;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.MalformedJwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.rmi.RemoteException;
import java.util.Collections;
import java.util.Optional;

@Component
public class JwtFilter extends OncePerRequestFilter {

    JwtAuth jwtAuth;
    UserRepository userRepository;

    @Autowired
    public JwtFilter(JwtAuth jwtAuth, UserRepository userRepository) {
        this.jwtAuth = jwtAuth;
        this.userRepository = userRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {

        String requestPath = request.getServletPath();

        if (requestPath.equals("/api/user/auth/register") || requestPath.equals("/api/user/auth/login")) {
            filterChain.doFilter(request, response);
            return;
        }


        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        try {
            String token = header.substring(7).trim();
            String userEmail = jwtAuth.validateToken(token);

            if (userEmail != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                if (userRepository.findByEmail(userEmail).isEmpty()) {
                    throw new RuntimeException("User not found");
                } else {
                    Optional<User> u = userRepository.findByEmail(userEmail);
                    SimpleGrantedAuthority authority = new SimpleGrantedAuthority("ROLE_" + u.get().getRole().name());
                    UsernamePasswordAuthenticationToken usernamePasswordAuthenticationToken = new UsernamePasswordAuthenticationToken(userEmail, null, Collections.singletonList(authority));
                    SecurityContextHolder.getContext().setAuthentication(usernamePasswordAuthenticationToken);
                }
            }

            filterChain.doFilter(request, response);

        } catch (MalformedJwtException e) {
            throw new RuntimeException("Invalid JWT token format");
        }
        catch (ExpiredJwtException e) {
            throw new RuntimeException("JWT token has expired");
        } catch (RuntimeException e) {
            throw new RuntimeException(e.getMessage());
        }
//        catch (Exception e) {
////            sendErrorResponse(response, "Authentication failed");
//        }
    }
}
