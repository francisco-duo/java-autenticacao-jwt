package com.projeto.autenticacao.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.UUID;

@Service
public class JwtService {

    private final SecretKey secretKey;
    private final long expiration;

    public JwtService(
        // Injeta as configurações que estão no application.preperties
        @Value("${api.security.jwt.secret}") String secret,
        @Value("${api.security.jwt.expiration}") long expiration
    ) {
        // Contrói a chave
        // Cria uma chave criptográfica compátivel com HMAC
        this.secretKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
        // Tempo de expiração do token
        this.expiration = expiration;
    }

    // Gerar um token para um usuário
    // O algoritmo exige uma chave com tamanho suficiente
    // Recebe um usuário reconhecido pelo Spring Security e produz um JWT
    public String generateToken(UserDetails userDetails) {
        
        Date agora = new Date();

        // Calculo da expiração
        Date expiracao = new Date(agora.getTime() + expiration);

        // Construção do jwt
        return Jwts.builder()
            .id(UUID.randomUUID().toString())   // Identificador único do JWT
            .subject(userDetails.getUsername()) // Identifica o usuário
            .issuedAt(agora)                    // Registra quando o token foi emitido
            .expiration(expiracao)              // Define quando o token expira
            .signWith(secretKey)                // Assina o token com a chave
            .compact();                         // Produz a string JWT final
    }

    // Extrai o email do usuário do token
    public String extractUsername(String token) {

        return extractAllClaims(token).getSubject();
    }

    // Verifica se o token é válido para determinado usuário
    public boolean isTokenValid(
        String token,
        UserDetails userDetails
    ) {

        final String username = extractUsername(token);

        return username.equals(userDetails.getUsername()) && !isTokenExpired(token);
    }

    // Verifica se o token expirou
    private boolean isTokenExpired(String token) {

        return extractAllClaims(token)
            .getExpiration()
            .before(new Date());
    }

    // Extrai as informações do token e valida sua assinatura
    private Claims extractAllClaims(String token) {

        // Valida a assinatura
        // Recebe o token -> Verifica sua assinatura usando nossa chave secreta
        // Analisa o conteúdo do token -> Retorna suas informações

        // Se tentar modificar o conteúdo do token, a assinatura não será valida
        return Jwts.parser()
            .verifyWith(secretKey)
            .build()
            .parseSignedClaims(token)
            .getPayload();
    }

    public String extractJti(String token) {
        return extractAllClaims(token).getId();
    }

    public Date extractExpiration(String token) {
        return extractAllClaims(token).getExpiration();
    }
}
