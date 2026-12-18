package com.projeto.autenticacao.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;

import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.projeto.autenticacao.service.RevogacaoTokenService;

import java.io.IOException;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    /*
     * OncePerRequestFilete -> cria um filtro que é executado uma vez por requisição
     * dentro do fluxo normal de processamento. Evita que o código seja executado
     * repetidamente de maneira desnecessária durante o processamento de uma mesma
     * requisição
     * 
     * JwtService Interpretar e validar o JWT
     * UserDetailService Buscar o usuário no banco
     */
    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;
    private final RevogacaoTokenService revogacaoTokenService;

    public JwtAuthenticationFilter(
            JwtService jwtService,
            UserDetailsService userDetailsService,
            RevogacaoTokenService revogacaoTokenService) {

        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
        this.revogacaoTokenService = revogacaoTokenService;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {

        // Lendo o cabeçalho Authorization
        final String authorizationHeader = request.getHeader("Authorization");

        // Se não existir Authorization ou não começar com Bearer,
        // continua a cadeia sem autentica ninguém.
        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer")) {

            filterChain.doFilter(request, response);
            return;
        }

        // Extrai o token
        final String token = authorizationHeader.substring(7);
        final String email;
        final String jti;

        try {
            email = jwtService.extractUsername(token);
            jti = jwtService.extractJti(token);
        } catch (RuntimeException exception) {
            filterChain.doFilter(request, response);
            return;
        }

        if (revogacaoTokenService.estaRevogado(jti)) {
            filterChain.doFilter(request, response);
            return;
        }

        // Evita autenticar novamente se já existir autenticação.
        if (email != null &&
                SecurityContextHolder.getContext().getAuthentication() == null) {

            try {
                UserDetails userDetails = userDetailsService.loadUserByUsername(email);

                if (jwtService.isTokenValid(token, userDetails)
                        && userDetails.isEnabled()
                        && userDetails.isAccountNonLocked()
                        && userDetails.isAccountNonExpired()
                        && userDetails.isCredentialsNonExpired()) {

                    UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                            userDetails,
                            null,
                            userDetails.getAuthorities());

                    authentication.setDetails(
                            new WebAuthenticationDetailsSource()
                                    .buildDetails(request));

                    SecurityContextHolder.getContext()
                            .setAuthentication(authentication);
                }

            } catch (RuntimeException exception) {
                SecurityContextHolder.clearContext();
            }
        }

        filterChain.doFilter(request, response);
    }
}
