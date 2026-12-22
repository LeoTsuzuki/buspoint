package com.buspoint.usuario.administrador;

import com.buspoint.exception.RecursoNaoEncontradoException;
import com.buspoint.exception.RegraNegocioException;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.List;

import com.buspoint.usuario.Usuario;
import com.buspoint.usuario.UsuarioRepository;
import com.buspoint.usuario.enums.LoginUsuario;
import com.buspoint.usuario.enums.StatusUsuario;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class AdministradorService {

    private final AdministradorRepository repository;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final StatusUsuario statusUsuario;

    public AdministradorService(AdministradorRepository repository,
        UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.statusUsuario = StatusUsuario.ATIVO;
    }

    public List<Administrador> buscarTodos() {
        return repository.findAll();
    }

    public Administrador buscarPorId(Long id) {
        return repository.findById(id).orElseThrow(() ->
                new RecursoNaoEncontradoException("Usuario nao encontrado"));
    }

    @Transactional
    public Administrador cadastrar(CadastrarAdminDTO dados) {
        
        validarDuplicidade(dados, null);

        String senha = dados.getSenha();

        if (senha == null || senha.isBlank()) {
            throw new RegraNegocioException("Informe a senha");
        }
        // O limite do BCrypt e medido em bytes, nao em caracteres.
        if (senha.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new RegraNegocioException("A senha excede 72 bytes");
        }

        Administrador adminCadastrado = new Administrador();

        adminCadastrado.setNomeUsuario(dados.getNome());
        adminCadastrado.setEmailUsuario(dados.getEmail());
        adminCadastrado.setFotoUsuario(dados.getFoto());
        adminCadastrado.setSenhaUsuario(passwordEncoder.encode(senha));
        adminCadastrado.setTelefoneUsuario(dados.getTelefone());

        //Regras do sistema
        adminCadastrado.setStatusUsuario(StatusUsuario.PENDENTE);
        adminCadastrado.setLoginUsuario(LoginUsuario.ADMINISTRADOR);

        return repository.save(adminCadastrado);
    }

    @Transactional
    public Administrador atualizar(Long id, CadastrarAdminDTO dados) {
        Administrador existente = buscarPorId(id);

        if (dados.getSenha() != null) {
            throw new RegraNegocioException("A edicao cadastral nao altera senhas. Omita senhaUsuario");
        }
        validarDuplicidade (dados, id);
        // Alteramos somente os campos cadastrais permitidos.
        existente.setNomeUsuario(dados.getNome());
        existente.setEmailUsuario(dados.getEmail());
        existente.setTelefoneUsuario(dados.getTelefone());
        
        
        return repository.saveAndFlush(existente);
    }

    @Transactional
    public void desativar(Long id) {
        Administrador existente = buscarPorId(id);
        existente.setStatusUsuario(StatusUsuario.INATIVO);
        repository.saveAndFlush(existente);
    }

    private void validarDuplicidade(CadastrarAdminDTO dados, Long id) {
        boolean emailEmUso;

        if (id == null) {
            emailEmUso = usuarioRepository.existsByEmailUsuario(dados.getEmail());

        } else {
            // Na edicao, o proprio usuario pode manter seu email e login.
            emailEmUso = usuarioRepository.existsByEmailUsuarioAndIdUsuarioNot(dados.getEmail(), id);
        }
        if (emailEmUso) {
            throw new RegraNegocioException("Email ja cadastrado");
        }

    }
    @Transactional
    public void alterarStatusUsuario(Long id, StatusUsuario novoStatus) {
        // 1. Busca o usuário no banco de dados ou lança um erro caso não exista
        Usuario usuario = usuarioRepository.findById(id)
        .orElseThrow(() -> new RuntimeException("Usuário com ID " + id + " não encontrado"));

        // 2. Altera o status do usuário
        usuario.setStatusUsuario(novoStatus);

        // 3. Salva as alterações no banco de dados
        usuarioRepository.save(usuario);
    }

    @Transactional
    public ResetarSenhaResponseDTO resetarSenhaUsuario(Long id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário com ID " + id + " não encontrado."));

        if (usuario.getStatusUsuario() != StatusUsuario.ATIVO) {
            throw new RegraNegocioException("Só é possível resetar a senha de usuários com status ATIVO.");
        }

        String senhaTemporaria = gerarSenhaTemporaria();
        usuario.setSenhaUsuario(passwordEncoder.encode(senhaTemporaria));
        usuarioRepository.save(usuario);

        return new ResetarSenhaResponseDTO(
                usuario.getIdUsuario(),
                usuario.getNomeUsuario(),
                usuario.getEmailUsuario(),
                senhaTemporaria,
                "Senha resetada com sucesso."
        );
    }

    private String gerarSenhaTemporaria() {
        final String maiusculas = "ABCDEFGHJKLMNPQRSTUVWXYZ";
        final String minusculas = "abcdefghijkmnopqrstuvwxyz";
        final String numeros = "23456789";
        final String especiais = "@#$%&*";
        final String todos = maiusculas + minusculas + numeros + especiais;
        SecureRandom random = new SecureRandom();

        StringBuilder sb = new StringBuilder(10);
        sb.append(maiusculas.charAt(random.nextInt(maiusculas.length())));
        sb.append(minusculas.charAt(random.nextInt(minusculas.length())));
        sb.append(numeros.charAt(random.nextInt(numeros.length())));
        sb.append(especiais.charAt(random.nextInt(especiais.length())));
        for (int i = 4; i < 10; i++) {
            sb.append(todos.charAt(random.nextInt(todos.length())));
        }

        char[] chars = sb.toString().toCharArray();
        for (int i = chars.length - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            char tmp = chars[i];
            chars[i] = chars[j];
            chars[j] = tmp;
        }
        return new String(chars);
    }
}
