package com.buspoint.usuario;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

import com.buspoint.usuario.enums.LoginUsuario;
import com.buspoint.usuario.enums.StatusUsuario;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByLoginUsuario(String loginUsuario);

    boolean existsByEmailUsuario(String emailUsuario);

    boolean existsByLoginUsuario(LoginUsuario loginUsuario);

    boolean existsByEmailUsuarioAndIdUsuarioNot(String emailUsuario, Long idUsuario);

    boolean existsByLoginUsuarioAndIdUsuarioNot(LoginUsuario loginUsuario, Long idUsuario);

    Optional <Usuario> findByEmailUsuario(String emailUsuario);

    Optional<Usuario> findByNomeUsuario(String nomeUsuario);

    // CORREÇÃO: Utiliza 'findBy' + NomeDoAtributo e retorna uma List com o tipo Enum correto
    List<Usuario> findByStatusUsuario(StatusUsuario statusUsuario);
}
