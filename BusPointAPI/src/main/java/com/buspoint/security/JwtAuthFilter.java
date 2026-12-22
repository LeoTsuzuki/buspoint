package com.buspoint.security;

import com.buspoint.usuario.UsuarioRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        var tokenJWT = recuperarToken(request);
    try {
        if (tokenJWT != null) {
            var subject = jwtUtil.getSubject(tokenJWT);
            
            // Substitua 'findByEmail' pelo método real do seu UsuarioRepository se for diferente
            var usuario = usuarioRepository.findByEmailUsuario(subject) 
                    .orElseThrow(() -> new RuntimeException("Usuário não encontrado."));

            var authentication = new UsernamePasswordAuthenticationToken(usuario, null, usuario.getAuthorities());
            SecurityContextHolder.getContext().setAuthentication(authentication);
        }
    } catch (Exception e) {
            // CORREÇÃO: Substituir o "throw new RuntimeException" por uma resposta HTTP bem formatada
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED); // Retorna HTTP 401
        response.setContentType("application/json");
        response.getWriter().write("{\"erro\": \"Sessão expirada ou token inválido\"}");
        return; // Interrompe o filtro para que o Spring não gere um Erro 500      
        }   

        filterChain.doFilter(request, response);
    }

    private String recuperarToken(HttpServletRequest request) {
        var authorizationHeader = request.getHeader("Authorization");
        if (authorizationHeader != null) {
            return authorizationHeader.replace("Bearer ", "");
        }
        return null;
    }
}