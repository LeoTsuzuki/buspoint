package com.buspoint.usuario.aluno;

import com.buspoint.exception.RecursoNaoEncontradoException;
import com.buspoint.exception.RegraNegocioException;

import java.nio.charset.StandardCharsets;
import java.util.List;

import com.buspoint.usuario.UsuarioRepository;
import com.buspoint.usuario.aluno.dto.CadastrarAlunoDTO;
import com.buspoint.usuario.enums.LoginUsuario;
import com.buspoint.usuario.enums.StatusUsuario;
import com.buspoint.usuario.motorista.Motorista;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class AlunoService {

    private final AlunoRepository alunoRepository;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;



    public AlunoService(AlunoRepository alunoRepository,
            UsuarioRepository usuarioRepository, 
            PasswordEncoder passwordEncoder) {
        this.alunoRepository = alunoRepository;
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<Aluno> buscarTodos() {
        return alunoRepository.findAll();
    }

    public Aluno buscarPorId(Long id) {
        return alunoRepository.findById(id).orElseThrow(() ->
                new RecursoNaoEncontradoException("Usuario nao encontrado"));
    }

    @Transactional
    public void cadastrar (CadastrarAlunoDTO dados) {
        
        if (dados.getSenha() == null || dados.getSenha().isBlank()) {
            throw new RegraNegocioException("A senha é obrigatória.");
        }

        validarDuplicidade(dados, null);

        String senha = dados.getSenha();
        if (senha == null || senha.isBlank()) {
            throw new RegraNegocioException("Informe a senha");
        }
        // O limite do BCrypt e medido em bytes, nao em caracteres.
        if (senha.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new RegraNegocioException("A senha excede 72 bytes");
        }

            // 3. Conversão do DTO para a Entidade e aplicação das travas de segurança
        Aluno alunoCadastrar = new Aluno();
        alunoCadastrar.setNomeUsuario(dados.getNome());
        alunoCadastrar.setEmailUsuario(dados.getEmail());
        alunoCadastrar.setTelefoneUsuario(dados.getTelefone());
        alunoCadastrar.setSenhaUsuario(passwordEncoder.encode(dados.getSenha()));
        alunoCadastrar.setPeriodo(dados.getPeriodo());
        alunoCadastrar.setMatricula(Integer.valueOf(dados.getMatricula()));

        try {
       alunoCadastrar.setMatricula(Integer.parseInt(dados.getMatricula().toString()));

       } catch (NumberFormatException e) {

       throw new IllegalArgumentException("A matrícula deve conter apenas números válidos.");
}

        // Travas do sistema
        alunoCadastrar.setStatusUsuario(StatusUsuario.PENDENTE);
        alunoCadastrar.setLoginUsuario(LoginUsuario.ALUNO);

        // 4. Salva no banco
        alunoRepository.save(alunoCadastrar);
    }

    @Transactional
    public Aluno atualizar(Long id, CadastrarAlunoDTO dados) {
        Aluno existente = buscarPorId(id);

        if (dados.getSenha() != null) {
            throw new RegraNegocioException("A edicao cadastral nao altera senhas. Omita senhaUsuario");
        }

        validarDuplicidade(dados, id);
        // Alteramos somente os campos cadastrais permitidos.
        existente.setNomeUsuario(dados.getNome());
        existente.setEmailUsuario(dados.getEmail());
        existente.setTelefoneUsuario(dados.getTelefone());
        existente.setPeriodo(dados.getPeriodo());
        return alunoRepository.saveAndFlush(existente);
    }

    @Transactional
    public void desativar(Long id) {
        Aluno existente = buscarPorId(id);
        existente.setStatusUsuario(StatusUsuario.INATIVO);
        alunoRepository.saveAndFlush(existente);
    }

    private void validarDuplicidade(CadastrarAlunoDTO dados, Long id) {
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
        boolean identificadorEmUso = id == null
                ? alunoRepository.existsByMatricula(Integer.valueOf(dados.getMatricula()))
                : alunoRepository.existsByMatriculaAndIdUsuarioNot(Integer.valueOf(dados.getMatricula()), id);
        if (identificadorEmUso) {
            throw new RegraNegocioException("NumeroMatricula ja cadastrado");
        }
    }
}
