package com.buspoint.userdetails;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.buspoint.usuario.UsuarioRepository;

@Service 
public class AutenticaService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;

    public AutenticaService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Override 
    public UserDetails loadUserByUsername (String emailUsuario) throws UsernameNotFoundException{
        return usuarioRepository.findByEmailUsuario(emailUsuario).
        orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado"));
    }
}
