package com.file_upload.fileApp.security;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.file_upload.fileApp.entity.Token;
import com.file_upload.fileApp.service.TokenService;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;

@Component
@AllArgsConstructor
public class TokenAuthFilter extends OncePerRequestFilter {

    private final TokenService tokenService;
    private final TokenGenerator tokenGenerator;

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getServletPath();
        return path.equals("/auth/login") || path.equals("/auth/register");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        String header = request.getHeader("Authorization");

        if (header != null && header.startsWith("Bearer ")) {
            Token token = tokenService.findByToken(tokenGenerator.hashToken(header.substring(7)));

            if (token != null && token.getExpiresAt() != null
                    && token.getExpiresAt().isAfter(LocalDateTime.now())) {
                var auth = new UsernamePasswordAuthenticationToken(token.getBearer(), null, List.of());
                SecurityContextHolder.getContext().setAuthentication(auth);
            }
        }
        // Token yoksa veya geçersizse kimlik set edilmez, Security 401 döner
        chain.doFilter(request, response);
    }
}
