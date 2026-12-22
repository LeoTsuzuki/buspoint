package com.buspoint.security;

import java.time.Instant;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTCreationException;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.buspoint.usuario.Usuario;

@Component 
public class JwtUtil {
    @Value("${api.security.token.secret}")
    private String secret;

    public String gerarToken(Usuario usuario) {
        try {
            Algorithm algoritmo = Algorithm.HMAC256(secret);
            return JWT.create()
                    .withIssuer("BusPoint-API")
                    .withSubject(usuario.getEmailUsuario())
                    .withClaim("id", usuario.getIdUsuario()) // Útil para requisições Mobile
                    .withClaim("perfil", usuario.getLoginUsuario().name())
                    .withExpiresAt(dataExpiracao())
                    .sign(algoritmo);

        } catch (JWTCreationException exception){
            throw new RuntimeException("Erro ao gerar token JWT", exception);
        }
    }

    public String getSubject(String tokenJWT) {
        try {
            Algorithm algoritmo = Algorithm.HMAC256(secret);
            return JWT.require(algoritmo)
                    .withIssuer("BusPoint-API")
                    .build()
                    .verify(tokenJWT)
                    .getSubject();
                    
        } catch (JWTVerificationException exception) {
            throw new RuntimeException("Token JWT inválido ou expirado!");
        }
    }

    private Instant dataExpiracao() {
        return Instant.now().plusSeconds(8 * 60 * 60); // 8 horas, independente do fuso do servidor
    }
}
