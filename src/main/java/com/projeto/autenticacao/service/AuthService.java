package com.projeto.autenticacao.service;

import com.projeto.autenticacao.dto.LoginRequestDTO;
import com.projeto.autenticacao.dto.LoginResponseDTO;
import com.projeto.autenticacao.model.Usuario;
import com.projeto.autenticacao.repository.UsuarioRepository;
import com.projeto.autenticacao.security.JwtService;
import com.projeto.autenticacao.security.UsuarioDetails;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private RefreshTokenService refreshTokenService;
    private UsuarioRepository usuarioRepository;
    private final long expiration;

    public AuthService(
            AuthenticationManager authenticationManager,
            JwtService jwtService,
            RefreshTokenService refreshTokenService,
            UsuarioRepository usuarioRepository,
            @Value("${api.security.jwt.expiration}") long expiration) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.refreshTokenService = refreshTokenService;
        this.usuarioRepository = usuarioRepository;
        this.expiration = expiration;
    }

    public LoginResponseDTO login(LoginRequestDTO dto) {

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        dto.email(),
                        dto.senha()));

        UserDetails userDetails = (UserDetails) authentication.getPrincipal();

        Usuario usuario = usuarioRepository
                .findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new IllegalStateException(
                        "Usuário autenticado não encontrado."));

        String accessToken = jwtService.generateToken(userDetails);

        String refreshToken = refreshTokenService.criar(usuario);

        return new LoginResponseDTO(
                accessToken,
                refreshToken,
                "Bearer",
                expiration);
    }

    public LoginResponseDTO renovarAccessToken(String tokenRefresh) {
        /*
            Valida o Refresh Token
            Recupera o usuário associado
            Gerar um novo Access Token
        */
        Usuario usuario = refreshTokenService.validar(tokenRefresh);
        
        UserDetails userDetails = new UsuarioDetails(usuario);

        String novoAccessToken = jwtService.generateToken(userDetails);

        return new LoginResponseDTO(
            novoAccessToken,
            tokenRefresh,
            "Bearer",
            expiration
        );
    }
}
