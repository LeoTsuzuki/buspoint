package com.buspoint.auth;

import com.buspoint.auth.dto.AlterarSenhaRequestDTO;
import com.buspoint.auth.dto.LoginRequestDTO;
import com.buspoint.auth.dto.LoginResponseDTO;
import com.buspoint.exception.RecursoNaoEncontradoException;
import com.buspoint.exception.RegraNegocioException;
import com.buspoint.security.JwtUtil;
import com.buspoint.usuario.Usuario;
import com.buspoint.usuario.UsuarioRepository;
import com.buspoint.usuario.enums.StatusUsuario;

import jakarta.validation.Valid;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthenticationManager manager;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @PostMapping("/login")
    public ResponseEntity<?> efetuarLogin(@RequestBody @Valid LoginRequestDTO dados) {

        var authenticationToken = new UsernamePasswordAuthenticationToken(dados.email(), dados.senha());
        var authentication = manager.authenticate(authenticationToken);

        var usuarioAutenticado = (Usuario) authentication.getPrincipal();
        StatusUsuario statusUsuario = usuarioAutenticado.getStatusUsuario();

        if (statusUsuario == StatusUsuario.PENDENTE || statusUsuario == StatusUsuario.INATIVO) {
            throw new RuntimeException("Usuário não está ativo. Status: " + statusUsuario);
        }

        var tokenJWT = jwtUtil.gerarToken(usuarioAutenticado);
        String tipoLogin = usuarioAutenticado.getLoginUsuario().name();

        return ResponseEntity.ok(new LoginResponseDTO(tokenJWT, tipoLogin));
    }

    @Transactional
    @PatchMapping("/alterar-senha")
    public ResponseEntity<Map<String, String>> alterarSenha(
            @AuthenticationPrincipal Usuario usuarioAutenticado,
            @RequestBody @Valid AlterarSenhaRequestDTO dados) {

        if (usuarioAutenticado == null) {
            throw new RegraNegocioException("Usuário não autenticado.");
        }

        Usuario usuario = usuarioRepository.findById(usuarioAutenticado.getIdUsuario())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado."));

        if (usuario.getStatusUsuario() != StatusUsuario.ATIVO) {
            throw new RegraNegocioException("Apenas usuários com status ATIVO podem alterar a senha.");
        }

        if (!passwordEncoder.matches(dados.senhaAtual(), usuario.getSenhaUsuario())) {
            throw new RegraNegocioException("A senha atual está incorreta.");
        }

        if (dados.novaSenha().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new RegraNegocioException("A nova senha excede o limite de 72 bytes.");
        }

        if (passwordEncoder.matches(dados.novaSenha(), usuario.getSenhaUsuario())) {
            throw new RegraNegocioException("A nova senha deve ser diferente da senha atual.");
        }

        usuario.setSenhaUsuario(passwordEncoder.encode(dados.novaSenha()));
        usuarioRepository.save(usuario);

        return ResponseEntity.ok(Map.of("mensagem", "Senha alterada com sucesso."));
    }
}
